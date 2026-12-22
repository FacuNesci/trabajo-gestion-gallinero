package com.gallinero.util;

import com.google.gson.Gson;
import com.sun.net.httpserver.Headers;
import com.sun.net.httpserver.HttpExchange;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Utilidades HTTP reutilizables para manejar CORS, lectura de JSON y envío de respuestas
 * sobre {@link HttpExchange}.
 */
public final class HttpUtils {

    private static final String PREFIJO_BEARER = "Bearer ";

    private HttpUtils(){
    }

    /**
     * Agrega encabezados CORS a la respuesta y resuelve peticiones preflight {@code OPTIONS}.
     *
     * @param exchange Intercambio HTTP actual.
     * @return {@code true} si la petición era {@code OPTIONS} y ya fue respondida (el controlador debe hacer {@code return});
     *         {@code false} si debe continuar el procesamiento normal.
     * @throws IOException Si ocurre un error al escribir los encabezados.
     */
    public static boolean manejarCorsYPreflight(HttpExchange exchange) throws IOException{
        Headers headers = exchange.getResponseHeaders();
        headers.set("Access-Control-Allow-Origin", "*");
        headers.set("Access-Control-Allow-Methods", "GET, POST, PUT, PATCH, DELETE, OPTIONS");
        headers.set("Access-Control-Allow-Headers", "Authorization, Content-Type");

        if ("OPTIONS".equalsIgnoreCase(exchange.getRequestMethod())) {
            exchange.sendResponseHeaders(204, -1);
            exchange.close();
            return true;
        }
        return false;
    }

    /**
     * Lee el cuerpo de la petición HTTP como UTF-8 y lo deserializa al tipo indicado.
     *
     * @param exchange Intercambio HTTP actual.
     * @param gson     Instancia de {@link Gson} configurada.
     * @param clase    Clase destino del DTO.
     * @param <T>      Tipo del DTO.
     * @return Instancia deserializada del DTO, o {@code null} si el cuerpo estaba vacío.
     * @throws IOException Si ocurre un error al leer el stream.
     */
    public static <T> T leerBodyJson(HttpExchange exchange, Gson gson, Class<T> clase) throws IOException {
        try (InputStream in = exchange.getRequestBody()){
            byte[] bytes = in.readAllBytes();
            String raw = new String(bytes, StandardCharsets.UTF_8);
            if (raw.isBlank()) {
                return null;
            }
            return gson.fromJson(raw, clase);
        }
    }

    /**
     * Serializa un objeto a JSON y lo envía como respuesta HTTP con el código de estado indicado.
     *
     * @param exchange Intercambio HTTP actual.
     * @param status   Código de estado HTTP (ej. 200, 201).
     * @param payload  Objeto o colección a serializar.
     * @param gson     Instancia de {@link Gson} configurada.
     * @throws IOException Si ocurre un error al escribir la respuesta.
     */
    public static void enviarJson(HttpExchange exchange, int status, Object payload, Gson gson) throws IOException {
        String json = gson.toJson(payload);
        byte[] body = json.getBytes(StandardCharsets.UTF_8);

        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
        exchange.sendResponseHeaders(status, body.length);
        try (OutputStream out = exchange.getResponseBody()) {
            out.write(body);
        }
    }

    /**
     * Envía una respuesta de error estructurada en formato {@code {"error": "mensaje"}}.
     *
     * @param exchange Intercambio HTTP actual.
     * @param status   Código de estado HTTP de error (ej. 400, 404, 405, 500).
     * @param mensaje  Descripción legible del error.
     * @param gson     Instancia de {@link Gson} configurada.
     * @throws IOException Si ocurre un error al escribir la respuesta.
     */
    public static void enviarError(HttpExchange exchange, int status, String mensaje, Gson gson) throws IOException {
        Map<String, String> errorBody = new LinkedHashMap<>();
        errorBody.put("error", mensaje);
        enviarJson(exchange, status, errorBody, gson);
    }

    /**
     * Lee el encabezado Authorization con formato Bearer y valida el token
     * contra SesionManager.
     *
     * @param exchange Intercambio HTTP actual.
     * @return El id_usuario de la sesión activa, o null si falta el encabezado o el token no es válido.
     */
    public static Integer extraerUsuarioAutenticado(HttpExchange exchange) {
        if (exchange == null) {
            return null;
        }
        String autorizacion = exchange.getRequestHeaders().getFirst("Authorization");
        if (autorizacion == null || !autorizacion.regionMatches(true, 0, PREFIJO_BEARER, 0, PREFIJO_BEARER.length())) {
            return null;
        }
        String token = autorizacion.substring(PREFIJO_BEARER.length()).trim();
        if (token.isEmpty()) {
            return null;
        }
        return SesionManager.obtenerUsuarioId(token);
    }
}