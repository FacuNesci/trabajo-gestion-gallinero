package com.gallinero.controller;

import com.gallinero.dto.BajaGallinaRequestDTO;
import com.gallinero.dto.BajaGallinaResponseDTO;
import com.gallinero.dto.BajaGallinaUpdateDTO;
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
 * Controlador HTTP para gestionar el recurso /api/bajas.
 * Rutas soportadas:
 * - GET /api/bajas: lista todas las bajas con filtro opcional por lote.
 * - POST /api/bajas: registra una nueva baja de gallinas.
 * - PATCH /api/bajas/{idBaja}: actualiza parcialmente una baja existente.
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
        Integer idUsuarioAutenticado = HttpUtils.extraerUsuarioAutenticado(exchange);
        if (idUsuarioAutenticado == null) {
            HttpUtils.enviarError(exchange, 401, "No autorizado", gson);
            return;
        }
        int idUsuario = idUsuarioAutenticado;

        String method = exchange.getRequestMethod();
        String path = exchange.getRequestURI().getPath();

        try {
            if ("/api/bajas".equals(path) || "/api/bajas/".equals(path)) {
                if ("GET".equalsIgnoreCase(method)) {
                    listarBajas(exchange, idUsuario);
                    return;
                }
                if ("POST".equalsIgnoreCase(method)) {
                    registrarBaja(exchange, idUsuario);
                    return;
                }
                HttpUtils.enviarError(exchange, 405, "Método HTTP no permitido para /api/bajas", gson);
                return;
            }

            if (path.startsWith("/api/bajas/")) {
                String segmento = quitarBarraFinal(path.substring("/api/bajas/".length()));
                if ("PATCH".equalsIgnoreCase(method)) {
                    actualizarParcialBaja(exchange, segmento, idUsuario);
                    return;
                }
                HttpUtils.enviarError(exchange, 405, "Método HTTP no permitido para /api/bajas/{idBaja}", gson);
                return;
            }

            HttpUtils.enviarError(exchange, 404, "Ruta no encontrada", gson);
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

    private void listarBajas(HttpExchange exchange, int idUsuario) throws SQLException, IOException {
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
            registros = bajaGallinaService.listarPorLote(idUsuario, nroLote);
        } else {
            registros = bajaGallinaService.listarTodas(idUsuario);
        }

        List<BajaGallinaResponseDTO> respuesta = new ArrayList<>();
        for (BajaGallina b : registros) {
            respuesta.add(BajaGallinaResponseDTO.desdeEntidad(b));
        }

        HttpUtils.enviarJson(exchange, 200, respuesta, gson);
    }

    private void actualizarParcialBaja(HttpExchange exchange, String segmento, int idUsuario) throws SQLException, IOException {
        int idBaja = parsearIdBaja(segmento);
        BajaGallinaUpdateDTO dto = HttpUtils.leerBodyJson(exchange, gson, BajaGallinaUpdateDTO.class);
        if (dto == null) {
            HttpUtils.enviarError(exchange, 400, "El cuerpo JSON es obligatorio", gson);
            return;
        }

        BajaGallina bajaActualizada = bajaGallinaService.actualizarBaja(idUsuario, idBaja, dto);
        HttpUtils.enviarJson(exchange, 200, BajaGallinaResponseDTO.desdeEntidad(bajaActualizada), gson);
    }

    private int parsearIdBaja(String segmento) {
        try {
            return Integer.parseInt(segmento.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("El idBaja debe ser un entero válido");
        }
    }

    private String quitarBarraFinal(String segmento) {
        String resultado = segmento;
        while (resultado.endsWith("/")) {
            resultado = resultado.substring(0, resultado.length() - 1);
        }
        return resultado;
    }

    private void registrarBaja(HttpExchange exchange, int idUsuario) throws SQLException, IOException {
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

        bajaGallinaService.registrarBaja(idUsuario, nuevaBaja);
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