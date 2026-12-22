package com.gallinero.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * Utilidades para hashear y verificar contraseñas con salt aleatorio y SHA-256.
 * El formato guardado es saltBase64:hashBase64.
 */
public final class PasswordUtil {

    private static final int LONGITUD_SALT = 16;
    private static final String ALGORITMO = "SHA-256";
    private static final SecureRandom RANDOM = new SecureRandom();

    private PasswordUtil() {
    }

    /**
     * Genera un salt aleatorio, calcula SHA-256 sobre la concatenación del salt y la
     * contraseña, y devuelve ambos valores codificados en Base64 separados por dos puntos.
     *
     * @param password Contraseña en texto plano.
     * @return Cadena con el formato saltBase64:hashBase64.
     * @throws IllegalArgumentException Si la contraseña es nula.
     */
    public static String hashear(String password) {
        if (password == null) {
            throw new IllegalArgumentException("La contraseña no puede ser nula");
        }
        byte[] salt = new byte[LONGITUD_SALT];
        RANDOM.nextBytes(salt);
        byte[] hash = calcularHash(salt, password);
        return Base64.getEncoder().encodeToString(salt) + ":" + Base64.getEncoder().encodeToString(hash);
    }

    /**
     * Recalcula el hash con el salt almacenado y lo compara de forma constante
     * contra el hash guardado.
     *
     * @param password     Contraseña en texto plano a verificar.
     * @param hashGuardado Cadena con el formato saltBase64:hashBase64.
     * @return true si la contraseña coincide, false en caso contrario o si el formato es inválido.
     */
    public static boolean verificar(String password, String hashGuardado) {
        if (password == null || hashGuardado == null) {
            return false;
        }
        String[] partes = hashGuardado.split(":", -1);
        if (partes.length != 2) {
            return false;
        }
        try {
            byte[] salt = Base64.getDecoder().decode(partes[0]);
            byte[] hashEsperado = Base64.getDecoder().decode(partes[1]);
            byte[] hashCalculado = calcularHash(salt, password);
            return MessageDigest.isEqual(hashEsperado, hashCalculado);
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    private static byte[] calcularHash(byte[] salt, String password) {
        byte[] passwordBytes = password.getBytes(StandardCharsets.UTF_8);
        byte[] entrada = new byte[salt.length + passwordBytes.length];
        System.arraycopy(salt, 0, entrada, 0, salt.length);
        System.arraycopy(passwordBytes, 0, entrada, salt.length, passwordBytes.length);
        try {
            MessageDigest digest = MessageDigest.getInstance(ALGORITMO);
            return digest.digest(entrada);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("No se encontró el algoritmo " + ALGORITMO, e);
        }
    }
}
