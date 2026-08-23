package com.example.machinetest.security;

import com.example.machinetest.repository.RevokedTokenRepository;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import javax.crypto.SecretKey;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TokenRevocationServiceTest {

    @Mock
    private RevokedTokenRepository revokedTokenRepository;

    @Mock
    private JwtService jwtService;

    @Test
    void storesOnlyAHashWhenRevokingToken() {
        String token = "signed-token";
        var claims = Jwts.claims().expiration(java.util.Date.from(Instant.now().plusSeconds(60))).build();
        when(jwtService.extractAllClaims(token)).thenReturn(claims);
        TokenRevocationService service = new TokenRevocationService(revokedTokenRepository, jwtService);

        service.revoke(token);

        ArgumentCaptor<com.example.machinetest.entity.RevokedToken> captor =
                ArgumentCaptor.forClass(com.example.machinetest.entity.RevokedToken.class);
        verify(revokedTokenRepository).save(captor.capture());
        assertNotEquals(token, captor.getValue().getTokenHash());
        assertEquals(64, captor.getValue().getTokenHash().length());
    }
}