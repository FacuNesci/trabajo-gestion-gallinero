package com.gallinero.controller;

import com.gallinero.dto.CompraAlimentoRequestDTO;
import com.gallinero.dto.CompraAlimentoResponseDTO;
import com.gallinero.dto.CompraAlimentoUpdateDTO;
import com.gallinero.model.CompraAlimento;
import com.gallinero.service.FinanzasService;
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

/**
 * Controlador HTTP para gestionar el recurso {@code /api/compras-alimento}.
 * Rutas soportadas:
 * - GET /api/compras-alimento: Lista todas las compras de alimento.
 * - POST /api/compras-alimento: Registra una nueva compra de alimento.
 * - PATCH /api/compras-alimento/{idCompra}: actualiza parcialmente una compra existente.
 */
public class CompraAlimentoController implements HttpHandler {

    private final FinanzasService finanzasService;
    private final Gson gson;

    public CompraAlimentoController(FinanzasService finanzasService, Gson gson) {
        this.finanzasService = Objects.requireNonNull(finanzasService, "finanzasService no puede ser nulo");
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
            if ("/api/compras-alimento".equals(path) || "/api/compras-alimento/".equals(path)) {
                if ("GET".equalsIgnoreCase(method)) {
                    listarCompras(exchange, idUsuario);
                    return;
                }
                if ("POST".equalsIgnoreCase(method)) {
                    registrarCompra(exchange, idUsuario);
                    return;
                }
                HttpUtils.enviarError(exchange, 405, "Método HTTP no permitido para /api/compras-alimento", gson);
                return;
            }

            if (path.startsWith("/api/compras-alimento/")) {
                String segmento = quitarBarraFinal(path.substring("/api/compras-alimento/".length()));
                if ("PATCH".equalsIgnoreCase(method)) {
                    actualizarParcialCompra(exchange, segmento, idUsuario);
                    return;
                }
                HttpUtils.enviarError(exchange, 405, "Método HTTP no permitido para /api/compras-alimento/{idCompra}", gson);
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

    private void listarCompras(HttpExchange exchange, int idUsuario) throws SQLException, IOException {
        List<CompraAlimento> compras = finanzasService.listarComprasAlimento(idUsuario);
        List<CompraAlimentoResponseDTO> respuesta = new ArrayList<CompraAlimentoResponseDTO>();
        for (CompraAlimento compra : compras) {
            respuesta.add(CompraAlimentoResponseDTO.desdeEntidad(compra));
        }
        HttpUtils.enviarJson(exchange, 200, respuesta, gson);
    }

    private void actualizarParcialCompra(HttpExchange exchange, String segmento, int idUsuario) throws SQLException, IOException {
        int idCompra = parsearIdCompra(segmento);
        CompraAlimentoUpdateDTO dto = HttpUtils.leerBodyJson(exchange, gson, CompraAlimentoUpdateDTO.class);
        if (dto == null) {
            HttpUtils.enviarError(exchange, 400, "El cuerpo JSON es obligatorio", gson);
            return;
        }

        CompraAlimento compraActualizada = finanzasService.actualizarCompraAlimento(idUsuario, idCompra, dto);
        HttpUtils.enviarJson(exchange, 200, CompraAlimentoResponseDTO.desdeEntidad(compraActualizada), gson);
    }

    private int parsearIdCompra(String segmento) {
        try {
            return Integer.parseInt(segmento.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("El idCompra debe ser un entero válido");
        }
    }

    private String quitarBarraFinal(String segmento) {
        String resultado = segmento;
        while (resultado.endsWith("/")) {
            resultado = resultado.substring(0, resultado.length() - 1);
        }
        return resultado;
    }

    private void registrarCompra(HttpExchange exchange, int idUsuario) throws SQLException, IOException {
        CompraAlimentoRequestDTO dto = HttpUtils.leerBodyJson(exchange, gson, CompraAlimentoRequestDTO.class);
        if (dto == null) {
            HttpUtils.enviarError(exchange, 400, "El cuerpo JSON es obligatorio", gson);
            return;
        }

        String tipoAlimento = "";
        if (dto.getTipoAlimento() != null) {
            tipoAlimento = dto.getTipoAlimento().trim();
        }

        String proveedor = null;
        if (dto.getProveedor() != null) {
            proveedor = dto.getProveedor().trim();
        }

        CompraAlimento nuevaCompra = new CompraAlimento(
                dto.getFechaCompra(),
                tipoAlimento,
                dto.getCantidadBolsas(),
                dto.getPrecioPorBolsa(),
                proveedor
        );

        finanzasService.registrarCompraAlimento(idUsuario, nuevaCompra);
        HttpUtils.enviarJson(exchange, 201, CompraAlimentoResponseDTO.desdeEntidad(nuevaCompra), gson);
    }
}
