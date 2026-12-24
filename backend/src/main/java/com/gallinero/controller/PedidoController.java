package com.gallinero.controller;

import com.gallinero.dto.PedidoRequestDTO;
import com.gallinero.dto.PedidoResponseDTO;
import com.gallinero.dto.PedidoUpdateDTO;
import com.gallinero.model.Pedido;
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
 * Controlador HTTP para gestionar el recurso {@code /api/pedidos}.
 * Rutas soportadas:
 * - GET /api/pedidos: Lista todos los pedidos.
 * - POST /api/pedidos: Registra un nuevo pedido.
 * - PATCH /api/pedidos/{idPedido}: actualiza parcialmente un pedido existente.
 */
public class PedidoController implements HttpHandler {

    private final FinanzasService finanzasService;
    private final Gson gson;

    public PedidoController(FinanzasService finanzasService, Gson gson) {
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
            if ("/api/pedidos".equals(path) || "/api/pedidos/".equals(path)) {
                if ("GET".equalsIgnoreCase(method)) {
                    listarPedidos(exchange, idUsuario);
                    return;
                }
                if ("POST".equalsIgnoreCase(method)) {
                    registrarPedido(exchange, idUsuario);
                    return;
                }
                HttpUtils.enviarError(exchange, 405, "Método HTTP no permitido para /api/pedidos", gson);
                return;
            }

            if (path.startsWith("/api/pedidos/")) {
                String segmento = quitarBarraFinal(path.substring("/api/pedidos/".length()));
                if ("PATCH".equalsIgnoreCase(method)) {
                    actualizarParcialPedido(exchange, segmento, idUsuario);
                    return;
                }
                HttpUtils.enviarError(exchange, 405, "Método HTTP no permitido para /api/pedidos/{idPedido}", gson);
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

    private void listarPedidos(HttpExchange exchange, int idUsuario) throws SQLException, IOException {
        List<Pedido> pedidos = finanzasService.listarPedidos(idUsuario);
        List<PedidoResponseDTO> respuesta = new ArrayList<PedidoResponseDTO>();
        for (Pedido pedido : pedidos) {
            respuesta.add(PedidoResponseDTO.desdeEntidad(pedido));
        }
        HttpUtils.enviarJson(exchange, 200, respuesta, gson);
    }

    private void actualizarParcialPedido(HttpExchange exchange, String segmento, int idUsuario) throws SQLException, IOException {
        int idPedido = parsearIdPedido(segmento);
        PedidoUpdateDTO dto = HttpUtils.leerBodyJson(exchange, gson, PedidoUpdateDTO.class);
        if (dto == null) {
            HttpUtils.enviarError(exchange, 400, "El cuerpo JSON es obligatorio", gson);
            return;
        }

        Pedido pedidoActualizado = finanzasService.actualizarPedido(idUsuario, idPedido, dto);
        HttpUtils.enviarJson(exchange, 200, PedidoResponseDTO.desdeEntidad(pedidoActualizado), gson);
    }

    private int parsearIdPedido(String segmento) {
        try {
            return Integer.parseInt(segmento.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("El idPedido debe ser un entero válido");
        }
    }

    private String quitarBarraFinal(String segmento) {
        String resultado = segmento;
        while (resultado.endsWith("/")) {
            resultado = resultado.substring(0, resultado.length() - 1);
        }
        return resultado;
    }

    private void registrarPedido(HttpExchange exchange, int idUsuario) throws SQLException, IOException {
        PedidoRequestDTO dto = HttpUtils.leerBodyJson(exchange, gson, PedidoRequestDTO.class);
        if (dto == null) {
            HttpUtils.enviarError(exchange, 400, "El cuerpo JSON es obligatorio", gson);
            return;
        }

        String tipoMaplePedido = "";
        if (dto.getTipoMaplePedido() != null) {
            tipoMaplePedido = dto.getTipoMaplePedido().trim();
        }

        String cliente = null;
        if (dto.getCliente() != null) {
            cliente = dto.getCliente().trim();
        }

        Pedido nuevoPedido = new Pedido(
                dto.getFechaPedido(),
                dto.getCantidadMaples(),
                tipoMaplePedido,
                dto.getPrecioPorMaple(),
                cliente,
                dto.isVendido()
        );

        finanzasService.registrarPedido(idUsuario, nuevoPedido);
        HttpUtils.enviarJson(exchange, 201, PedidoResponseDTO.desdeEntidad(nuevoPedido), gson);
    }
}
