package com.gallinero.controller;

import com.gallinero.dto.AuthResponseDTO;
import com.gallinero.dto.LoginRequestDTO;
import com.gallinero.dto.RegisterRequestDTO;
import com.gallinero.service.AuthService;
import com.gallinero.util.HttpUtils;
import com.google.gson.Gson;
import com.google.gson.JsonSyntaxException;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.IOException;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

/**
 * Controlador HTTP para el recurso /api/auth.
 * Rutas soportadas:
 * - POST /api/auth/register
 * - POST /api/auth/login
 * - POST /api/auth/logout
 */
public class AuthController implements HttpHandler {

    private static final String PREFIJO_SUBRUTAS = "/api/auth/";
    private static final String PREFIJO_BEARER = "Bearer ";
    private static final String SUBRUTA_REGISTER = "register";
    private static final String SUBRUTA_LOGIN = "login";
    private static final String SUBRUTA_LOGOUT = "logout";

    private final AuthService authService;
    private final Gson gson;

    /**
     * Construye el controlador con el servicio y el serializador indicados.
     *
     * @param authService Servicio de autenticación.
     * @param gson        Instancia configurada de Gson.
     */
    public AuthController(AuthService authService, Gson gson) {
        this.authService = Objects.requireNonNull(authService, "authService no puede ser nulo");
        this.gson = Objects.requireNonNull(gson, "gson no puede ser nulo");
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        if (HttpUtils.manejarCorsYPreflight(exchange)) {
            return;
        }

        String method = exchange.getRequestMethod();
        String path = exchange.getRequestURI().getPath();

        try {
            if (!path.startsWith(PREFIJO_SUBRUTAS)) {
                HttpUtils.enviarError(exchange, 404, "Ruta no encontrada", gson);
                return;
            }

            String subruta = quitarBarraFinal(path.substring(PREFIJO_SUBRUTAS.length()));

            if (SUBRUTA_REGISTER.equals(subruta)) {
                if (!validarPost(exchange, method, SUBRUTA_REGISTER)) {
                    return;
                }
                registrar(exchange);
                return;
            }

            if (SUBRUTA_LOGIN.equals(subruta)) {
                if (!validarPost(exchange, method, SUBRUTA_LOGIN)) {
                    return;
                }
                login(exchange);
                return;
            }

            if (SUBRUTA_LOGOUT.equals(subruta)) {
                if (!validarPost(exchange, method, SUBRUTA_LOGOUT)) {
                    return;
                }
                logout(exchange);
                return;
            }

            HttpUtils.enviarError(exchange, 404, "Ruta no encontrada", gson);
        } catch (SecurityException e) {
            HttpUtils.enviarError(exchange, 401, e.getMessage(), gson);
        } catch (IllegalArgumentException e) {
            HttpUtils.enviarError(exchange, 400, e.getMessage(), gson);
        } catch (JsonSyntaxException e) {
            HttpUtils.enviarError(exchange, 400, "El cuerpo JSON tiene un formato inválido", gson);
        } catch (SQLException e) {
            e.printStackTrace(System.err);
            HttpUtils.enviarError(exchange, 500, "Error de base de datos al procesar la solicitud", gson);
        } catch (Exception e) {
            e.printStackTrace(System.err);
            HttpUtils.enviarError(exchange, 500, "Error interno del servidor", gson);
        }
    }

    private boolean validarPost(HttpExchange exchange, String method, String subruta) throws IOException {
        if ("POST".equalsIgnoreCase(method)) {
            return true;
        }
        HttpUtils.enviarError(exchange, 405, "Método HTTP no permitido para " + PREFIJO_SUBRUTAS + subruta, gson);
        return false;
    }

    private void registrar(HttpExchange exchange) throws IOException, SQLException {
        RegisterRequestDTO dto = HttpUtils.leerBodyJson(exchange, gson, RegisterRequestDTO.class);
        if (dto == null) {
            HttpUtils.enviarError(exchange, 400, "El cuerpo JSON es obligatorio", gson);
            return;
        }
        AuthResponseDTO respuesta = authService.registrar(dto);
        HttpUtils.enviarJson(exchange, 201, respuesta, gson);
    }

    private void login(HttpExchange exchange) throws IOException, SQLException {
        LoginRequestDTO dto = HttpUtils.leerBodyJson(exchange, gson, LoginRequestDTO.class);
        if (dto == null) {
            HttpUtils.enviarError(exchange, 400, "El cuerpo JSON es obligatorio", gson);
            return;
        }
        AuthResponseDTO respuesta = authService.login(dto);
        HttpUtils.enviarJson(exchange, 200, respuesta, gson);
    }

    private void logout(HttpExchange exchange) throws IOException {
        authService.logout(extraerToken(exchange));
        Map<String, String> cuerpo = new LinkedHashMap<>();
        cuerpo.put("mensaje", "Sesión cerrada");
        HttpUtils.enviarJson(exchange, 200, cuerpo, gson);
    }

    private String extraerToken(HttpExchange exchange) {
        String autorizacion = exchange.getRequestHeaders().getFirst("Authorization");
        if (autorizacion == null || !autorizacion.regionMatches(true, 0, PREFIJO_BEARER, 0, PREFIJO_BEARER.length())) {
            return null;
        }
        String token = autorizacion.substring(PREFIJO_BEARER.length()).trim();
        if (token.isEmpty()) {
            return null;
        }
        return token;
    }

    private String quitarBarraFinal(String segmento) {
        String resultado = segmento;
        while (resultado.endsWith("/")) {
            resultado = resultado.substring(0, resultado.length() - 1);
        }
        return resultado;
    }
}
