package com.gallinero.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class SesionManagerTest {

    @Test
    public void crearSesionAsociaTokenAlUsuario() {
        String token = SesionManager.crearSesion(7);

        try {
            assertTrue(token != null && !token.isBlank());
            assertEquals(Integer.valueOf(7), SesionManager.obtenerUsuarioId(token));
        } finally {
            SesionManager.cerrarSesion(token);
        }
    }

    @Test
    public void sesionesDistintasConservanSuPropioUsuario() {
        String tokenUno = SesionManager.crearSesion(1);
        String tokenDos = SesionManager.crearSesion(2);

        try {
            assertNotEquals(tokenUno, tokenDos);
            assertEquals(Integer.valueOf(1), SesionManager.obtenerUsuarioId(tokenUno));
            assertEquals(Integer.valueOf(2), SesionManager.obtenerUsuarioId(tokenDos));
        } finally {
            SesionManager.cerrarSesion(tokenUno);
            SesionManager.cerrarSesion(tokenDos);
        }
    }

    @Test
    public void cerrarSesionInvalidaSoloElTokenIndicado() {
        String tokenUno = SesionManager.crearSesion(1);
        String tokenDos = SesionManager.crearSesion(2);

        try {
            SesionManager.cerrarSesion(tokenUno);

            assertNull(SesionManager.obtenerUsuarioId(tokenUno));
            assertEquals(Integer.valueOf(2), SesionManager.obtenerUsuarioId(tokenDos));
        } finally {
            SesionManager.cerrarSesion(tokenUno);
            SesionManager.cerrarSesion(tokenDos);
        }
    }

    @Test
    public void obtenerUsuarioIdConTokenNuloOVacioDevuelveNull() {
        assertNull(SesionManager.obtenerUsuarioId(null));
        assertNull(SesionManager.obtenerUsuarioId(""));
        assertNull(SesionManager.obtenerUsuarioId("   "));
        assertNull(SesionManager.obtenerUsuarioId("token-inexistente"));
    }

    @Test
    public void cerrarSesionConTokenNuloOVacioNoLanzaExcepcion() {
        SesionManager.cerrarSesion(null);
        SesionManager.cerrarSesion("");
        SesionManager.cerrarSesion("   ");
    }
}
