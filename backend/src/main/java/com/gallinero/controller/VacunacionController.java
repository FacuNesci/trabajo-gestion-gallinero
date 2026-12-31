package com.gallinero.controller;

import com.gallinero.dto.VacunacionRequestDTO;
import com.gallinero.dto.VacunacionResponseDTO;
import com.gallinero.dto.VacunacionUpdateDTO;
import com.gallinero.model.Vacunacion;
import com.gallinero.service.VacunacionService;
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
 * Controlador HTTP para gestionar el recurso {@code /api/vacunacion}.
 * Rutas soportadas:
 * - GET /api/vacunacion: Lista las vacunaciones (admite query param opcional nroLote).
 * - POST /api/vacunacion: Registra una nueva vacunación para un lote.
 * - PATCH /api/vacunacion/{idVacunacion}: actualiza parcialmente una vacunación existente.
 */
public class VacunacionController implements HttpHandler {

    private final VacunacionService vacunacionService;
    private final Gson gson;

    public VacunacionController(VacunacionService vacunacionService, Gson gson) {
        this.vacunacionService = Objects.requireNonNull(vacunacionService, "vacunacionService no puede ser nulo");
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
            if ("/api/vacunacion".equals(path) || "/api/vacunacion/".equals(path)) {
                if ("GET".equalsIgnoreCase(method)) {
                    listarVacunaciones(exchange, idUsuario);
                    return;
                }
                if ("POST".equalsIgnoreCase(method)) {
                    registrarVacunacion(exchange, idUsuario);
                    return;
                }
                HttpUtils.enviarError(exchange, 405, "Método HTTP no permitido para /api/vacunacion", gson);
                return;
            }

            if (path.startsWith("/api/vacunacion/")) {
                String segmento = quitarBarraFinal(path.substring("/api/vacunacion/".length()));
                if ("PATCH".equalsIgnoreCase(method)) {
                    actualizarParcialVacunacion(exchange, segmento, idUsuario);
                    return;
                }
                HttpUtils.enviarError(exchange, 405, "Método HTTP no permitido para /api/vacunacion/{idVacunacion}", gson);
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

    private void listarVacunaciones(HttpExchange exchange, int idUsuario) throws SQLException, IOException {
        Map<String, String> params = parsearQueryParams(exchange.getRequestURI().getRawQuery());
        String nroLoteStr = params.get("nroLote");

        List<Vacunacion> registros;
        if (nroLoteStr != null && !nroLoteStr.trim().isEmpty()) {
            int nroLote;
            try {
                nroLote = Integer.parseInt(nroLoteStr.trim());
            } catch (NumberFormatException e) {
                HttpUtils.enviarError(exchange, 400, "El parámetro nroLote debe ser un entero válido", gson);
                return;
            }
            registros = vacunacionService.listarPorLote(idUsuario, nroLote);
        } else {
            registros = vacunacionService.listarTodas(idUsuario);
        }

        List<VacunacionResponseDTO> respuesta = new ArrayList<>();
        for (Vacunacion v : registros) {
            respuesta.add(VacunacionResponseDTO.desdeEntidad(v));
        }

        HttpUtils.enviarJson(exchange, 200, respuesta, gson);
    }

    private void actualizarParcialVacunacion(HttpExchange exchange, String segmento, int idUsuario) throws SQLException, IOException {
        int idVacunacion = parsearIdVacunacion(segmento);
        VacunacionUpdateDTO dto = HttpUtils.leerBodyJson(exchange, gson, VacunacionUpdateDTO.class);
        if (dto == null) {
            HttpUtils.enviarError(exchange, 400, "El cuerpo JSON es obligatorio", gson);
            return;
        }

        Vacunacion vacunacionActualizada = vacunacionService.actualizarVacunacion(idUsuario, idVacunacion, dto);
        HttpUtils.enviarJson(exchange, 200, VacunacionResponseDTO.desdeEntidad(vacunacionActualizada), gson);
    }

    private int parsearIdVacunacion(String segmento) {
        try {
            return Integer.parseInt(segmento.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("El idVacunacion debe ser un entero válido");
        }
    }

    private String quitarBarraFinal(String segmento) {
        String resultado = segmento;
        while (resultado.endsWith("/")) {
            resultado = resultado.substring(0, resultado.length() - 1);
        }
        return resultado;
    }

    private void registrarVacunacion(HttpExchange exchange, int idUsuario) throws SQLException, IOException {
        VacunacionRequestDTO dto = HttpUtils.leerBodyJson(exchange, gson, VacunacionRequestDTO.class);
        if (dto == null) {
            HttpUtils.enviarError(exchange, 400, "El cuerpo JSON es obligatorio", gson);
            return;
        }

        String tipoVacuna = "";
        if (dto.getTipoVacuna() != null) {
            tipoVacuna = dto.getTipoVacuna().trim();
        }

        String dosisOVia = "";
        if (dto.getDosisOVia() != null) {
            dosisOVia = dto.getDosisOVia().trim();
        }

        String observaciones = "";
        if (dto.getObservaciones() != null) {
            observaciones = dto.getObservaciones().trim();
        }

        Vacunacion nuevaVacunacion = new Vacunacion(
                0,
                dto.getNroLote(),
                dto.getFechaVacunacion(),
                tipoVacuna,
                dosisOVia,
                dto.getProximaFecha(),
                observaciones,
                dto.getMonto()
        );

        vacunacionService.registrarVacunacion(idUsuario, nuevaVacunacion);
        HttpUtils.enviarJson(exchange, 201, VacunacionResponseDTO.desdeEntidad(nuevaVacunacion), gson);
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