package org.marco.tools;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

@Service
public class BruteForceProtectionService {

    private static final Logger LOGGER = LogManager.getLogger(BruteForceProtectionService.class);
    private static final int MAX_ATTEMPT = 3;
    private static final long LOCK_TIME = TimeUnit.MINUTES.toMillis(5);

    private final Map<String, LoginAttemptState> attempts = new ConcurrentHashMap<>();

    private final Clock clock;

    public BruteForceProtectionService() {
        this(Clock.systemUTC());
    }

    BruteForceProtectionService(Clock clock) {
        this.clock = clock;
    }

    public void loginSucceeded(String key) {
        attempts.remove(key);
    }

    public void loginFailed(String username) {
        attempts.compute(username, (key, current) -> {
            long now = clock.millis();
            int failures = 1;

            if(current != null){
                if(current.lockedUntil() != null && now < current.lockedUntil()){
                    return current;
                }

                if(current.lockedUntil() == null){
                    failures = current.failedAttempts() + 1;
                }
            }

            if (failures >= MAX_ATTEMPT) {
                LOGGER.warn("Login temporarily locked | reason=LOGIN_LOCKOUT");
                return new LoginAttemptState(failures, now + LOCK_TIME);
            }

            return new LoginAttemptState(failures, null);
        });
    }

    public boolean isBlocked(String key) {
        LoginAttemptState state = attempts.get(key);

        if (state == null) {
            return false;
        }

        Long lockedUntil = state.lockedUntil();
        if(lockedUntil == null){
            return false;
        }

        if (clock.millis() >= lockedUntil) {
            attempts.remove(key,state);
            return false;
        }

        return true;
    }
}

record LoginAttemptState(
        int failedAttempts,
        Long lockedUntil
){}
