package com.gallinero.controller;

import com.gallinero.dto.ProduccionRequestDTO;
import com.gallinero.dto.ProduccionResponseDTO;
import com.gallinero.dto.ProduccionUpdateDTO;
import com.gallinero.model.Produccion;
import com.gallinero.service.ProduccionService;
import com.gallinero.util.HttpUtils;
import com.google.gson.Gson;
import com.google.gson.JsonSyntaxException;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.IOException;
import java.math.BigDecimal;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Controlador HTTP para gestionar el recurso /api/produccion.
 * Rutas soportadas:
 * - GET /api/produccion: lista la producción con filtros opcionales.
 * - GET /api/produccion/curva-postura/{nroLote}: devuelve la serie real e ideal de postura para un lote.
 * - POST /api/produccion: registra la producción diaria de un lote.
 * - PATCH /api/produccion/{fechaProduccion}: actualiza parcialmente una producción por fecha y lote.
 *   Requiere el parámetro de consulta nroLote para identificar el registro.
 */
public class ProduccionController implements HttpHandler {

    private final ProduccionService produccionService;
    private final Gson gson;

    public ProduccionController(ProduccionService produccionService, Gson gson) {
        this.produccionService = Objects.requireNonNull(produccionService, "produccionService no puede ser nulo");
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
            if ("/api/produccion".equals(path) || "/api/produccion/".equals(path)) {
                if ("GET".equalsIgnoreCase(method)) {
                    listarProduccion(exchange, idUsuario);
                    return;
                }
                if ("POST".equalsIgnoreCase(method)) {
                    registrarProduccion(exchange, idUsuario);
                    return;
                }
                HttpUtils.enviarError(exchange, 405, "Método HTTP no permitido para /api/produccion", gson);
                return;
            }

            if (path.startsWith("/api/produccion/curva-postura/")) {
                if (!"GET".equalsIgnoreCase(method)) {
                    HttpUtils.enviarError(exchange, 405, "Método HTTP no permitido para /api/produccion/curva-postura/{nroLote}", gson);
                    return;
                }
                String segmento = quitarBarraFinal(path.substring("/api/produccion/curva-postura/".length()));
                obtenerCurvaPostura(exchange, segmento, idUsuario);
                return;
            }

            if (path.startsWith("/api/produccion/")) {
                String segmento = quitarBarraFinal(path.substring("/api/produccion/".length()));
                if ("PATCH".equalsIgnoreCase(method)) {
                    actualizarParcialProduccion(exchange, segmento, idUsuario);
                    return;
                }
                HttpUtils.enviarError(exchange, 405, "Método HTTP no permitido para /api/produccion/{fechaProduccion}", gson);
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

    private void obtenerCurvaPostura(HttpExchange exchange, String segmento, int idUsuario) throws SQLException, IOException {
        int nroLote;
        try {
            nroLote = Integer.parseInt(segmento.trim());
        } catch (NumberFormatException e) {
            HttpUtils.enviarError(exchange, 400, "El número de lote debe ser un entero válido", gson);
            return;
        }

        List<com.gallinero.dto.PuntoCurvaPosturaDTO> respuesta = produccionService.obtenerCurvaPostura(idUsuario, nroLote);
        HttpUtils.enviarJson(exchange, 200, respuesta, gson);
    }

    private void listarProduccion(HttpExchange exchange, int idUsuario) throws SQLException, IOException {
        Map<String, String> params = parsearQueryParams(exchange.getRequestURI().getRawQuery());

        String nroLoteStr = params.get("nroLote");
        String desdeStr = params.get("desde");
        String hastaStr = params.get("hasta");

        Integer nroLote = null;
        if (nroLoteStr != null && !nroLoteStr.trim().isEmpty()) {
            try {
                nroLote = Integer.parseInt(nroLoteStr.trim());
            } catch (NumberFormatException e) {
                HttpUtils.enviarError(exchange, 400, "El parámetro nroLote debe ser un entero válido", gson);
                return;
            }
        }

        LocalDate desde = null;
        LocalDate hasta = null;
        if (desdeStr != null && !desdeStr.trim().isEmpty()) {
            try {
                desde = LocalDate.parse(desdeStr.trim());
            } catch (DateTimeParseException e) {
                HttpUtils.enviarError(exchange, 400, "El parámetro desde debe tener formato YYYY-MM-DD", gson);
                return;
            }
        }
        if (hastaStr != null && !hastaStr.trim().isEmpty()) {
            try {
                hasta = LocalDate.parse(hastaStr.trim());
            } catch (DateTimeParseException e) {
                HttpUtils.enviarError(exchange, 400, "El parámetro hasta debe tener formato YYYY-MM-DD", gson);
                return;
            }
        }

        if ((desde != null && hasta == null) || (desde == null && hasta != null)) {
            HttpUtils.enviarError(exchange, 400, "Debe enviar ambos parámetros de fecha: desde y hasta", gson);
            return;
        }

        List<Produccion> registros;
        if (nroLote != null && desde != null) {
            registros = produccionService.listarPorLoteYRangoFechas(idUsuario, nroLote, desde, hasta);
        } else if (nroLote != null) {
            registros = produccionService.listarPorLote(idUsuario, nroLote);
        } else if (desde != null) {
            registros = produccionService.listarPorRangoFechas(idUsuario, desde, hasta);
        } else {
            registros = produccionService.listarTodas(idUsuario);
        }

        List<ProduccionResponseDTO> respuesta = new ArrayList<>();
        for (Produccion p : registros) {
            respuesta.add(ProduccionResponseDTO.desdeEntidad(p));
        }

        HttpUtils.enviarJson(exchange, 200, respuesta, gson);
    }

    private void actualizarParcialProduccion(HttpExchange exchange, String segmento, int idUsuario) throws SQLException, IOException {
        LocalDate fechaProduccion = parsearFechaProduccion(segmento);

        Map<String, String> params = parsearQueryParams(exchange.getRequestURI().getRawQuery());
        String nroLoteStr = params.get("nroLote");
        if (nroLoteStr == null || nroLoteStr.trim().isEmpty()) {
            throw new IllegalArgumentException("El parámetro nroLote es obligatorio para actualizar una producción");
        }
        int nroLote = parsearNroLote(nroLoteStr);

        ProduccionUpdateDTO dto = HttpUtils.leerBodyJson(exchange, gson, ProduccionUpdateDTO.class);
        if (dto == null) {
            HttpUtils.enviarError(exchange, 400, "El cuerpo JSON es obligatorio", gson);
            return;
        }

        Produccion produccionActualizada = produccionService.actualizarProduccion(idUsuario, fechaProduccion, nroLote, dto);
        HttpUtils.enviarJson(exchange, 200, ProduccionResponseDTO.desdeEntidad(produccionActualizada), gson);
    }

    private LocalDate parsearFechaProduccion(String segmento) {
        try {
            return LocalDate.parse(segmento.trim());
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("La fecha de producción debe tener formato YYYY-MM-DD");
        }
    }

    private int parsearNroLote(String valor) {
        try {
            return Integer.parseInt(valor.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("El parámetro nroLote debe ser un entero válido");
        }
    }

    private String quitarBarraFinal(String segmento) {
        String resultado = segmento;
        while (resultado.endsWith("/")) {
            resultado = resultado.substring(0, resultado.length() - 1);
        }
        return resultado;
    }

    private void registrarProduccion(HttpExchange exchange, int idUsuario) throws SQLException, IOException {
        ProduccionRequestDTO dto = HttpUtils.leerBodyJson(exchange, gson, ProduccionRequestDTO.class);
        if (dto == null) {
            HttpUtils.enviarError(exchange, 400, "El cuerpo JSON es obligatorio", gson);
            return;
        }

        BigDecimal cantidadMaples;
        if (dto.getCantidadMaples() != null) {
            cantidadMaples = dto.getCantidadMaples();
        } else {
            cantidadMaples = BigDecimal.ZERO;
        }

        BigDecimal maplesJumbo;
        if (dto.getMaplesJumbo() != null) {
            maplesJumbo = dto.getMaplesJumbo();
        } else {
            maplesJumbo = BigDecimal.ZERO;
        }

        BigDecimal maplesExtra;
        if (dto.getMaplesExtra() != null) {
            maplesExtra = dto.getMaplesExtra();
        } else {
            maplesExtra = BigDecimal.ZERO;
        }

        BigDecimal maplesGrande;
        if (dto.getMaplesGrande() != null) {
            maplesGrande = dto.getMaplesGrande();
        } else {
            maplesGrande = BigDecimal.ZERO;
        }

        BigDecimal maplesMediano;
        if (dto.getMaplesMediano() != null) {
            maplesMediano = dto.getMaplesMediano();
        } else {
            maplesMediano = BigDecimal.ZERO;
        }

        BigDecimal maplesMedianito;
        if (dto.getMaplesMedianito() != null) {
            maplesMedianito = dto.getMaplesMedianito();
        } else {
            maplesMedianito = BigDecimal.ZERO;
        }

        BigDecimal maplesPrepostura;
        if (dto.getMaplesPrepostura() != null) {
            maplesPrepostura = dto.getMaplesPrepostura();
        } else {
            maplesPrepostura = BigDecimal.ZERO;
        }

        Produccion nuevaProduccion = new Produccion(
                dto.getFechaProduccion(),
                dto.getNroLote(),
                cantidadMaples,
                dto.getCantidadHuevos(),
                maplesJumbo,
                maplesExtra,
                maplesGrande,
                maplesMediano,
                maplesMedianito,
                maplesPrepostura
        );

        produccionService.registrarProduccion(idUsuario, nuevaProduccion);
        HttpUtils.enviarJson(exchange, 201, ProduccionResponseDTO.desdeEntidad(nuevaProduccion), gson);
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