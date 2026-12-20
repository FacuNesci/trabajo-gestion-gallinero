package com.gallinero.controller;

import com.gallinero.dto.BajaGallinaRequestDTO;
import com.gallinero.dto.BajaGallinaResponseDTO;
import com.gallinero.model.BajaGallina;
import com.gallinero.service.BajaGallinaService;
import com.gallinero.util.HttpUtils;
import com.google.gson.Gson;
import com.google.gson.JsonSyntaxException;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.IOException;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Controlador HTTP para gestionar el recurso {@code /api/bajas}.
 * <p>
 * Rutas soportadas:
 * <ul>
 *     <li>{@code GET /api/bajas} - Lista todas las bajas (admite query param opcional {@code nroLote}).</li>
 *     <li>{@code POST /api/bajas} - Registra una nueva baja de gallinas para un lote.</li>
 * </ul>
 * </p>
 */
public class BajaGallinaController implements HttpHandler {

    private final BajaGallinaService bajaGallinaService;
    private final Gson gson;

    public BajaGallinaController(BajaGallinaService bajaGallinaService, Gson gson) {
        this.bajaGallinaService = Objects.requireNonNull(bajaGallinaService, "bajaGallinaService no puede ser nulo");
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
            if ("/api/bajas".equals(path) || "/api/bajas/".equals(path)) {
                if ("GET".equalsIgnoreCase(method)) {
                    listarBajas(exchange);
                    return;
                }
                if ("POST".equalsIgnoreCase(method)) {
                    registrarBaja(exchange);
                    return;
                }
                HttpUtils.enviarError(exchange, 405, "Método HTTP no permitido para /api/bajas", gson);
                return;
            }

            HttpUtils.enviarError(exchange, 404, "Ruta no encontrada", gson);
        } catch (IllegalArgumentException e) {
            HttpUtils.enviarError(exchange, 400, e.getMessage(), gson);
        } catch (JsonSyntaxException e) {
            HttpUtils.enviarError(exchange, 400, "El cuerpo JSON tiene un formato inválido", gson);
        } catch (SQLException e) {
            e.printStackTrace();
            HttpUtils.enviarError(exchange, 500, "Error de base de datos al procesar la solicitud", gson);
        } catch (Exception e) {
            HttpUtils.enviarError(exchange, 500, "Error interno del servidor", gson);
        }
    }

    private void listarBajas(HttpExchange exchange) throws SQLException, IOException {
        Map<String, String> params = parsearQueryParams(exchange.getRequestURI().getRawQuery());
        String nroLoteStr = params.get("nroLote");

        List<BajaGallina> registros;
        if (nroLoteStr != null && !nroLoteStr.trim().isEmpty()) {
            int nroLote;
            try {
                nroLote = Integer.parseInt(nroLoteStr.trim());
            } catch (NumberFormatException e) {
                HttpUtils.enviarError(exchange, 400, "El parámetro nroLote debe ser un entero válido", gson);
                return;
            }
            registros = bajaGallinaService.listarPorLote(nroLote);
        } else {
            registros = bajaGallinaService.listarTodas();
        }

        List<BajaGallinaResponseDTO> respuesta = new ArrayList<>();
        for (BajaGallina b : registros) {
            respuesta.add(BajaGallinaResponseDTO.desdeEntidad(b));
        }

        HttpUtils.enviarJson(exchange, 200, respuesta, gson);
    }

    private void registrarBaja(HttpExchange exchange) throws SQLException, IOException {
        BajaGallinaRequestDTO dto = HttpUtils.leerBodyJson(exchange, gson, BajaGallinaRequestDTO.class);
        if (dto == null) {
            HttpUtils.enviarError(exchange, 400, "El cuerpo JSON es obligatorio", gson);
            return;
        }

        String motivo;
        if (dto.getMotivo() != null) {
            motivo = dto.getMotivo().trim();
        } else {
            motivo = "";
        }

        BajaGallina nuevaBaja = new BajaGallina(
                0,
                dto.getNroLote(),
                dto.getFechaBaja(),
                dto.getCantidadBajas(),
                motivo
        );

        bajaGallinaService.registrarBaja(nuevaBaja);
        HttpUtils.enviarJson(exchange, 201, BajaGallinaResponseDTO.desdeEntidad(nuevaBaja), gson);
    }

    private Map<String, String> parsearQueryParams(String query) {
        Map<String, String> params = new HashMap<>();
        if (query == null || query.trim().isEmpty()) {
            return params;
        }

        String[] pares = query.split("&");
        for (String par : pares) {
            int idx = par.indexOf('=');
            if (idx > 0) {
                String clave = URLDecoder.decode(par.substring(0, idx), StandardCharsets.UTF_8);
                String valor = URLDecoder.decode(par.substring(idx + 1), StandardCharsets.UTF_8);
                params.put(clave, valor);
            }
        }
        return params;
    }
}