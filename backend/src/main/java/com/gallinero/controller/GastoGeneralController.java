package com.gallinero.controller;

import com.gallinero.dto.GastoGeneralRequestDTO;
import com.gallinero.dto.GastoGeneralResponseDTO;
import com.gallinero.model.GastoGeneral;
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
 * Controlador HTTP para gestionar el recurso {@code /api/gastos}.
 * Rutas soportadas:
 * - GET /api/gastos: Lista todos los gastos generales.
 * - POST /api/gastos: Registra un nuevo gasto general.
 */
public class GastoGeneralController implements HttpHandler {

    private final FinanzasService finanzasService;
    private final Gson gson;

    public GastoGeneralController(FinanzasService finanzasService, Gson gson) {
        this.finanzasService = Objects.requireNonNull(finanzasService, "finanzasService no puede ser nulo");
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
            if ("/api/gastos".equals(path) || "/api/gastos/".equals(path)) {
                if ("GET".equalsIgnoreCase(method)) {
                    listarGastos(exchange);
                    return;
                }
                if ("POST".equalsIgnoreCase(method)) {
                    registrarGasto(exchange);
                    return;
                }
                HttpUtils.enviarError(exchange, 405, "Método HTTP no permitido para /api/gastos", gson);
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

    private void listarGastos(HttpExchange exchange) throws SQLException, IOException {
        List<GastoGeneral> gastos = finanzasService.listarGastosGenerales();
        List<GastoGeneralResponseDTO> respuesta = new ArrayList<GastoGeneralResponseDTO>();
        for (GastoGeneral gasto : gastos) {
            respuesta.add(GastoGeneralResponseDTO.desdeEntidad(gasto));
        }
        HttpUtils.enviarJson(exchange, 200, respuesta, gson);
    }

    private void registrarGasto(HttpExchange exchange) throws SQLException, IOException {
        GastoGeneralRequestDTO dto = HttpUtils.leerBodyJson(exchange, gson, GastoGeneralRequestDTO.class);
        if (dto == null) {
            HttpUtils.enviarError(exchange, 400, "El cuerpo JSON es obligatorio", gson);
            return;
        }

        String descripcion = "";
        if (dto.getDescripcion() != null) {
            descripcion = dto.getDescripcion().trim();
        }

        GastoGeneral nuevoGasto = new GastoGeneral(
                dto.getFechaGasto(),
                descripcion,
                dto.getMonto()
        );

        finanzasService.registrarGastoGeneral(nuevoGasto);
        HttpUtils.enviarJson(exchange, 201, GastoGeneralResponseDTO.desdeEntidad(nuevoGasto), gson);
    }
}
