package com.gallinero.util;

import org.junit.jupiter.api.Test;

import java.util.Base64;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class PasswordUtilTest {

    @Test
    public void hashearGeneraSaltYHashEnBase64() {
        String resultado = PasswordUtil.hashear("ClaveSegura123");

        String[] partes = resultado.split(":", -1);
        assertEquals(2, partes.length);
        assertEquals(16, Base64.getDecoder().decode(partes[0]).length);
        assertEquals(32, Base64.getDecoder().decode(partes[1]).length);
        assertTrue(PasswordUtil.verificar("ClaveSegura123", resultado));
    }

    @Test
    public void hashearDosVecesLaMismaClaveGeneraHashesDistintos() {
        String primerHash = PasswordUtil.hashear("ClaveSegura123");
        String segundoHash = PasswordUtil.hashear("ClaveSegura123");

        assertNotEquals(primerHash, segundoHash);
        assertTrue(PasswordUtil.verificar("ClaveSegura123", primerHash));
        assertTrue(PasswordUtil.verificar("ClaveSegura123", segundoHash));
    }

    @Test
    public void verificarRechazaClaveIncorrectaYFormatosInvalidos() {
        String hash = PasswordUtil.hashear("ClaveSegura123");

        assertFalse(PasswordUtil.verificar("OtraClave", hash));
        assertFalse(PasswordUtil.verificar("ClaveSegura123", "sinSeparador"));
        assertFalse(PasswordUtil.verificar("ClaveSegura123", "no-es-base64:no-es-base64"));
        assertFalse(PasswordUtil.verificar(null, hash));
        assertFalse(PasswordUtil.verificar("ClaveSegura123", null));
    }

    @Test
    public void hashearConClaveNulaLanzaExcepcion() {
        IllegalArgumentException excepcion = assertThrows(IllegalArgumentException.class, new org.junit.jupiter.api.function.Executable() {
            @Override
            public void execute() throws Throwable {
                PasswordUtil.hashear(null);
            }
        });

        assertEquals("La contraseña no puede ser nula", excepcion.getMessage());
    }
}
