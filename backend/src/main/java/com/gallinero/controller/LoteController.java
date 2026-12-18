package com.gallinero.controller;

import com.gallinero.dto.LoteRequestDTO;
import com.gallinero.dto.LoteResponseDTO;
import com.gallinero.model.Lote;
import com.gallinero.service.LoteService;
import com.gallinero.util.HttpUtils;
import com.google.gson.Gson;
import com.google.gson.JsonSyntaxException;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Controlador HTTP para gestionar el recurso {@code /api/lotes}.
 * <p>
 * Rutas soportadas:
 * <ul>
 *     <li>{@code GET /api/lotes} - Lista todos los lotes.</li>
 *     <li>{@code GET /api/lotes/{nroLote}} - Obtiene un lote por su número.</li>
 *     <li>{@code POST /api/lotes} - Registra un nuevo lote.</li>
 *     <li>{@code PUT /api/lotes/{nroLote}} - Actualiza un lote existente.</li>
 * </ul>
 * </p>
 */
public class LoteController implements HttpHandler {

    private final LoteService loteService;
    private final Gson gson;

    public LoteController(LoteService loteService, Gson gson) {
        this.loteService = Objects.requireNonNull(loteService, "loteService no puede ser nulo");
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
            if ("/api/lotes".equals(path) || "/api/lotes/".equals(path)) {
                if ("GET".equalsIgnoreCase(method)) {
                    listarLotes(exchange);
                    return;
                }
                if ("POST".equalsIgnoreCase(method)) {
                    registrarLote(exchange);
                    return;
                }
                HttpUtils.enviarError(exchange, 405, "Método HTTP no permitido para /api/lotes", gson);
                return;
            }

            if (path.startsWith("/api/lotes/")) {
                String segmento = path.substring("/api/lotes/".length());
                if ("GET".equalsIgnoreCase(method)) {
                    buscarPorNumero(exchange, segmento);
                    return;
                }
                if ("PUT".equalsIgnoreCase(method)) {
                    actualizarLote(exchange, segmento);
                    return;
                }
                HttpUtils.enviarError(exchange, 405, "Método HTTP no permitido para /api/lotes/{nroLote}", gson);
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

    private void listarLotes(HttpExchange exchange) throws SQLException, IOException {
        List<Lote> lotes = loteService.listarLotes();
        List<LoteResponseDTO> respuesta = new ArrayList<>();
        for (Lote lote : lotes) {
            respuesta.add(LoteResponseDTO.desdeEntidad(lote));
        }
        HttpUtils.enviarJson(exchange, 200, respuesta, gson);
    }

    private void buscarPorNumero(HttpExchange exchange, String segmento) throws SQLException, IOException {
        int nroLote;
        try {
            nroLote = Integer.parseInt(segmento.trim());
        } catch (NumberFormatException e) {
            HttpUtils.enviarError(exchange, 400, "El número de lote debe ser un entero válido", gson);
            return;
        }

        Optional<Lote> loteOpcional = loteService.buscarPorNumero(nroLote);
        if (loteOpcional.isEmpty()) {
            HttpUtils.enviarError(exchange, 404, "No existe el lote número " + nroLote, gson);
            return;
        }

        HttpUtils.enviarJson(exchange, 200, LoteResponseDTO.desdeEntidad(loteOpcional.get()), gson);
    }

    private void actualizarLote(HttpExchange exchange, String segmento) throws SQLException, IOException {
        int nroLote;
        try {
            nroLote = Integer.parseInt(segmento.trim());
        } catch (NumberFormatException e) {
            HttpUtils.enviarError(exchange, 400, "El número de lote debe ser un entero válido", gson);
            return;
        }

        LoteRequestDTO dto = HttpUtils.leerBodyJson(exchange, gson, LoteRequestDTO.class);
        if (dto == null) {
            HttpUtils.enviarError(exchange, 400, "El cuerpo JSON es obligatorio", gson);
            return;
        }

        int cantActual;
        if (dto.getCantGallinasActual() != null) {
            cantActual = dto.getCantGallinasActual();
        }else{
            cantActual = dto.getCantidadGallinasInicial();
        }

        Lote loteActualizado = new Lote(
                nroLote,
                dto.getFechaNacimiento(),
                dto.getCantidadGallinasInicial(),
                cantActual,
                dto.getRaza()
        );

        loteService.actualizarLote(loteActualizado);
        HttpUtils.enviarJson(exchange, 200, LoteResponseDTO.desdeEntidad(loteActualizado), gson);
    }

    private void registrarLote(HttpExchange exchange) throws SQLException, IOException {
        LoteRequestDTO dto = HttpUtils.leerBodyJson(exchange, gson, LoteRequestDTO.class);
        if (dto == null) {
            HttpUtils.enviarError(exchange, 400, "El cuerpo JSON es obligatorio", gson);
            return;
        }

        int cantActual;
        if (dto.getCantGallinasActual() != null) {
            cantActual = dto.getCantGallinasActual();
        }else{
            cantActual = dto.getCantidadGallinasInicial();
        }

        Lote nuevoLote = new Lote(
                dto.getNroLote(),
                dto.getFechaNacimiento(),
                dto.getCantidadGallinasInicial(),
                cantActual,
                dto.getRaza()
        );

        loteService.registrarLote(nuevoLote);
        HttpUtils.enviarJson(exchange, 201, LoteResponseDTO.desdeEntidad(nuevoLote), gson);
    }
}