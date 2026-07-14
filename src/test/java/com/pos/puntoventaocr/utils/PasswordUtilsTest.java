package com.pos.puntoventaocr.utils;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PasswordUtilsTest {

    @Test
    void generaUnHashYVerificaLaPasswordCorrecta() {
        String password = "Admin123!";
        String hash = PasswordUtils.hashPassword(password);

        assertNotEquals(password, hash);
        assertTrue(PasswordUtils.verificarPassword(password, hash));
        assertFalse(PasswordUtils.verificarPassword("incorrecta", hash));
    }

    @Test
    void rechazaPasswordsGuardadasComoTextoPlano() {
        assertFalse(PasswordUtils.verificarPassword("admin123", "admin123"));
    }

    @Test
    void validaLaFortalezaMinima() {
        assertTrue(PasswordUtils.validarFortaleza("clave123"));
        assertFalse(PasswordUtils.validarFortaleza("123456"));
        assertFalse(PasswordUtils.validarFortaleza("abcdef"));
        assertFalse(PasswordUtils.validarFortaleza("a1"));
    }
}
