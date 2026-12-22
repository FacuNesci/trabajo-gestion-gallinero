package com.gallinero.util;

import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Gestiona en memoria las sesiones activas asociando un token UUID al identificador
 * del usuario autenticado.
 */
public final class SesionManager {

    private static final ConcurrentHashMap<String, Integer> SESIONES = new ConcurrentHashMap<>();

    private SesionManager() {
    }

    /**
     * Crea una nueva sesión para el usuario indicado y devuelve el token generado.
     *
     * @param idUsuario Identificador del usuario autenticado.
     * @return Token UUID asociado a la sesión.
     */
    public static String crearSesion(int idUsuario) {
        String token = UUID.randomUUID().toString();
        SESIONES.put(token, idUsuario);
        return token;
    }

    /**
     * Obtiene el identificador de usuario asociado a un token válido.
     *
     * @param token Token de sesión recibido en la petición.
     * @return El id_usuario si la sesión existe, o null si el token es inválido o nulo.
     */
    public static Integer obtenerUsuarioId(String token) {
        if (token == null || token.isBlank()) {
            return null;
        }
        return SESIONES.get(token);
    }

    /**
     * Cierra la sesión asociada al token indicado, si existe.
     *
     * @param token Token de sesión a invalidar.
     */
    public static void cerrarSesion(String token) {
        if (token == null || token.isBlank()) {
            return;
        }
        SESIONES.remove(token);
    }
}
