package com.seaman.service;

import com.seaman.config.CryptographyConfig;
import io.jsonwebtoken.Jwts;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

import java.util.Base64;
import java.util.HashMap;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JwtTokenServiceTest {

    @Test
    void signsAndVerifiesLoginTokenWithConfiguredJwtKey() {
        var key = Jwts.SIG.HS256.key().build();
        new ApplicationContextRunner()
                .withUserConfiguration(CryptographyConfig.class, JwtTokenService.class)
                .withPropertyValues("jwt.secret=" + Base64.getEncoder().encodeToString(key.getEncoded()),
                        "encrypt.cert.key=" + Base64.getEncoder().encodeToString(new byte[32]))
                .run(context -> {
                    var service = context.getBean(JwtTokenService.class);
                    String token = service.generateToken(new HashMap<>(), "test-user");
                    var signed = Jwts.parser().verifyWith(key).build().parseSignedClaims(token);
                    assertEquals("HS256", signed.getHeader().getAlgorithm());
                    assertEquals("test-user", signed.getPayload().getSubject());
                    assertTrue(service.verifyToken(token));
                });
    }
}
