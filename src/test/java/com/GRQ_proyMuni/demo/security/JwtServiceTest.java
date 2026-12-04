package com.GRQ_proyMuni.demo.security;

import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JwtServiceTest {

    private static final String SECRET =
            "MunicipalidadReclamosAcademico2026ClaveJWT32Caracteres";

    @Test
    void generatesAndValidatesTokenWithTextSecret() {
        JwtService jwtService = jwtService(SECRET, 28_800_000);
        UserDetails user = user("usuario@correo.com");

        String token = jwtService.generateToken(user);

        assertEquals(user.getUsername(), jwtService.extractUsername(token));
        assertTrue(jwtService.isTokenValid(token, user));
    }

    @Test
    void rejectsExpiredToken() {
        JwtService jwtService = jwtService(SECRET, -1_000);
        UserDetails user = user("usuario@correo.com");

        String token = jwtService.generateToken(user);

        assertFalse(jwtService.isTokenValid(token, user));
    }

    @Test
    void rejectsTokenSignedWithAnotherSecret() {
        UserDetails user = user("usuario@correo.com");
        String token = jwtService(SECRET, 28_800_000).generateToken(user);
        JwtService otherService = jwtService(
                "OtraClaveMunicipalidad2026Con32CaracteresSeguros", 28_800_000);

        assertFalse(otherService.isTokenValid(token, user));
    }

    private static JwtService jwtService(String secret, long expiration) {
        JwtService service = new JwtService();
        ReflectionTestUtils.setField(service, "secret", secret);
        ReflectionTestUtils.setField(service, "expiration", expiration);
        return service;
    }

    private static UserDetails user(String username) {
        return User.withUsername(username)
                .password("not-used")
                .authorities("ROLE_USUARIO")
                .build();
    }
}
