package org.marco.tools;

import org.springframework.stereotype.Service;

import java.time.Clock;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

@Service
public class BruteForceProtectionService {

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

    public void loginFailed(String usename) {
        attempts.compute(usename, (key, current) ->{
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

            Long lockedUnil = failures >= 3 ? now + LOCK_TIME : null;
            return new LoginAttemptState(failures,lockedUnil);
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
