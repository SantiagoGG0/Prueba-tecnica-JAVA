package com.makers.loans.infrastructure.security;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class JwtUtilTest {

    private JwtUtil jwtUtil;

    @BeforeEach
    void setup() {
        jwtUtil = new JwtUtil("makers-loans-jwt-secret-key-production-2024-secure", 86400000L);
    }

    @Test
    void generaTokenValido() {
        String token = jwtUtil.generate("test@test.com", "USER");

        assertNotNull(token);
        assertTrue(jwtUtil.isValid(token));
    }

    @Test
    void tokenContieneDatosCorrectos() {
        String token = jwtUtil.generate("admin@test.com", "ADMIN");

        assertEquals("admin@test.com", jwtUtil.getEmail(token));
        assertEquals("ADMIN", jwtUtil.getRole(token));
    }

    @Test
    void tokenInvalidoRetornaFalso() {
        assertFalse(jwtUtil.isValid("este.no.es.valido"));
        assertFalse(jwtUtil.isValid(""));
        assertFalse(jwtUtil.isValid("solo.dos.partes"));
    }
}
