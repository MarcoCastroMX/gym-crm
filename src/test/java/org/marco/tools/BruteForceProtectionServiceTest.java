package org.marco.tools;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class BruteForceProtectionServiceTest {

    private static final String USERNAME = "Ana.Lopez";
    private static final String OTHER_USERNAME = "Luis.Perez";
    private static final Duration LOCK_DURATION = Duration.ofMinutes(5);

    private Instant now = Instant.parse("2026-01-01T00:00:00Z");
    private BruteForceProtectionService service;

    @BeforeEach
    void setUp() {
        Clock clock = mock(Clock.class);
        when(clock.millis()).thenAnswer(invocation -> now.toEpochMilli());
        service = new BruteForceProtectionService(clock);
    }

    @Test
    void isBlocked_returnsFalseForNewAccount() {
        assertFalse(service.isBlocked(USERNAME));
    }

    @Test
    void loginFailed_blocksOnlyTheAccountWithThreeFailures() {
        service.loginFailed(USERNAME);
        assertFalse(service.isBlocked(USERNAME));

        service.loginFailed(USERNAME);
        assertFalse(service.isBlocked(USERNAME));

        service.loginFailed(USERNAME);
        assertTrue(service.isBlocked(USERNAME));
        assertFalse(service.isBlocked(OTHER_USERNAME));
    }

    @Test
    void loginSucceeded_resetsPreviousFailures() {
        service.loginFailed(USERNAME);
        service.loginFailed(USERNAME);
        service.loginSucceeded(USERNAME);

        service.loginFailed(USERNAME);
        assertFalse(service.isBlocked(USERNAME));
        service.loginFailed(USERNAME);
        assertFalse(service.isBlocked(USERNAME));
        service.loginFailed(USERNAME);
        assertTrue(service.isBlocked(USERNAME));
    }

    @Test
    void isBlocked_expiresExactlyFiveMinutesAfterTheThirdFailure() {
        service.loginFailed(USERNAME);
        service.loginFailed(USERNAME);
        now = now.plus(Duration.ofMinutes(1));
        service.loginFailed(USERNAME);

        now = now.plus(LOCK_DURATION).minusMillis(1);
        assertTrue(service.isBlocked(USERNAME));

        now = now.plusMillis(1);
        assertFalse(service.isBlocked(USERNAME));
    }

    @Test
    void loginFailed_duringLockDoesNotExtendIt() {
        blockAccount();

        now = now.plus(Duration.ofMinutes(2));
        service.loginFailed(USERNAME);
        assertTrue(service.isBlocked(USERNAME));

        now = now.plus(Duration.ofMinutes(3));
        assertFalse(service.isBlocked(USERNAME));
    }

    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    void loginFailed_startsANewCountAfterLockExpires(boolean checkBeforeFailure) {
        blockAccount();
        now = now.plus(LOCK_DURATION);

        if (checkBeforeFailure) {
            assertFalse(service.isBlocked(USERNAME));
        }

        service.loginFailed(USERNAME);
        assertFalse(service.isBlocked(USERNAME));
        service.loginFailed(USERNAME);
        assertFalse(service.isBlocked(USERNAME));
        service.loginFailed(USERNAME);
        assertTrue(service.isBlocked(USERNAME));
    }

    private void blockAccount() {
        service.loginFailed(USERNAME);
        service.loginFailed(USERNAME);
        service.loginFailed(USERNAME);
    }
}
