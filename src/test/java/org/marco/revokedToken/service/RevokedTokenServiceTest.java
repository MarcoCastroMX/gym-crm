package org.marco.revokedToken.service;

import java.time.Clock;
import java.time.ZoneOffset;
import org.mockito.Mockito;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.marco.revokedToken.repository.RevokedTokenDao;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.Date;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verifyNoInteractions;

@ExtendWith(MockitoExtension.class)
class RevokedTokenServiceTest {
    @Test
    void cleanup_retainsTokensThroughTheClockTolerance() {
        Instant now = Instant.parse("2030-01-01T00:00:00Z");
        var cleanup = new RevokedTokenService(Clock.fixed(now, ZoneOffset.UTC));
        cleanup.setRevokedTokenDao(dao);
        cleanup.deleteAllExpiredTokens();
        Mockito.verify(dao).deleteAllExpiredTokens(Date.from(now.minusSeconds(60)));
    }

    private static final Instant EXPIRATION = Instant.parse("2030-01-01T00:00:00Z");

    @Mock
    private RevokedTokenDao dao;

    @InjectMocks
    private RevokedTokenService service;

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = " ")
    void revokedToken_rejectsMissingTokenId(String jti) {
        var expiration = Date.from(EXPIRATION);

        var exception = assertThrows(IllegalArgumentException.class, () -> service.revokedToken(jti, expiration));

        assertEquals("Token ID is required", exception.getMessage());
        verifyNoInteractions(dao);
    }

    @Test
    void revokedToken_rejectsMissingExpiration() {
        var exception = assertThrows(IllegalArgumentException.class, () -> service.revokedToken("token-id", null));

        assertEquals("Token expiration is required", exception.getMessage());
        verifyNoInteractions(dao);
    }

}
