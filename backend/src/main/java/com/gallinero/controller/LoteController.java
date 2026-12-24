package com.gallinero.controller;

import com.gallinero.dto.LoteRequestDTO;
import com.gallinero.dto.LoteResponseDTO;
import com.gallinero.dto.LoteUpdateDTO;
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
 * Controlador HTTP para gestionar el recurso /api/lotes.
 * Rutas soportadas:
 * - GET /api/lotes: lista todos los lotes.
 * - GET /api/lotes/{nroLote}: obtiene un lote por su número.
 * - POST /api/lotes: registra un nuevo lote.
 * - PUT /api/lotes/{nroLote}: actualiza un lote existente.
 * - PATCH /api/lotes/{nroLote}: actualiza parcialmente un lote existente.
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
        Integer idUsuarioAutenticado = HttpUtils.extraerUsuarioAutenticado(exchange);
        if (idUsuarioAutenticado == null) {
            HttpUtils.enviarError(exchange, 401, "No autorizado", gson);
            return;
        }
        int idUsuario = idUsuarioAutenticado;

        String method = exchange.getRequestMethod();
        String path = exchange.getRequestURI().getPath();

        try {
            if ("/api/lotes".equals(path) || "/api/lotes/".equals(path)) {
                if ("GET".equalsIgnoreCase(method)) {
                    listarLotes(exchange, idUsuario);
                    return;
                }
                if ("POST".equalsIgnoreCase(method)) {
                    registrarLote(exchange, idUsuario);
                    return;
                }
                HttpUtils.enviarError(exchange, 405, "Método HTTP no permitido para /api/lotes", gson);
                return;
            }

            if (path.startsWith("/api/lotes/")) {
                String segmento = quitarBarraFinal(path.substring("/api/lotes/".length()));
                if ("GET".equalsIgnoreCase(method)) {
                    buscarPorNumero(exchange, segmento, idUsuario);
                    return;
                }
                if ("PUT".equalsIgnoreCase(method)) {
                    actualizarLote(exchange, segmento, idUsuario);
                    return;
                }
                if ("PATCH".equalsIgnoreCase(method)) {
                    actualizarParcialLote(exchange, segmento, idUsuario);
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
            e.printStackTrace(System.err);
            HttpUtils.enviarError(exchange, 500, "Error de base de datos al procesar la solicitud", gson);
        } catch (Exception e) {
            e.printStackTrace(System.err);
            HttpUtils.enviarError(exchange, 500, "Error interno del servidor", gson);
        }
    }

    private void listarLotes(HttpExchange exchange, int idUsuario) throws SQLException, IOException {
        List<Lote> lotes = loteService.listarLotes(idUsuario);
        List<LoteResponseDTO> respuesta = new ArrayList<>();
        for (Lote lote : lotes) {
            respuesta.add(LoteResponseDTO.desdeEntidad(lote));
        }
        HttpUtils.enviarJson(exchange, 200, respuesta, gson);
    }

    private void buscarPorNumero(HttpExchange exchange, String segmento, int idUsuario) throws SQLException, IOException {
        int nroLote;
        try {
            nroLote = Integer.parseInt(segmento.trim());
        } catch (NumberFormatException e) {
            HttpUtils.enviarError(exchange, 400, "El número de lote debe ser un entero válido", gson);
            return;
        }

        Optional<Lote> loteOpcional = loteService.buscarPorNumero(idUsuario, nroLote);
        if (loteOpcional.isEmpty()) {
            HttpUtils.enviarError(exchange, 404, "No existe el lote número " + nroLote, gson);
            return;
        }

        HttpUtils.enviarJson(exchange, 200, LoteResponseDTO.desdeEntidad(loteOpcional.get()), gson);
    }

    private void actualizarLote(HttpExchange exchange, String segmento, int idUsuario) throws SQLException, IOException {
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

        loteService.actualizarLote(idUsuario, loteActualizado);
        HttpUtils.enviarJson(exchange, 200, LoteResponseDTO.desdeEntidad(loteActualizado), gson);
    }

    private void actualizarParcialLote(HttpExchange exchange, String segmento, int idUsuario) throws SQLException, IOException {
        int nroLote = parsearNroLote(segmento);
        LoteUpdateDTO dto = HttpUtils.leerBodyJson(exchange, gson, LoteUpdateDTO.class);
        if (dto == null) {
            HttpUtils.enviarError(exchange, 400, "El cuerpo JSON es obligatorio", gson);
            return;
        }

        Lote loteActualizado = loteService.actualizarLote(idUsuario, nroLote, dto);
        HttpUtils.enviarJson(exchange, 200, LoteResponseDTO.desdeEntidad(loteActualizado), gson);
    }

    private int parsearNroLote(String segmento) {
        try {
            return Integer.parseInt(segmento.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("El número de lote debe ser un entero válido");
        }
    }

    private String quitarBarraFinal(String segmento) {
        String resultado = segmento;
        while (resultado.endsWith("/")) {
            resultado = resultado.substring(0, resultado.length() - 1);
        }
        return resultado;
    }

    private void registrarLote(HttpExchange exchange, int idUsuario) throws SQLException, IOException {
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

        loteService.registrarLote(idUsuario, nuevoLote);
        HttpUtils.enviarJson(exchange, 201, LoteResponseDTO.desdeEntidad(nuevoLote), gson);
    }
}