package com.gallinero.controller;

import com.gallinero.dto.ResumenFinancieroDTO;
import com.gallinero.service.FinanzasService;
import com.gallinero.util.HttpUtils;
import com.google.gson.Gson;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.IOException;
import java.math.BigDecimal;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * Controlador HTTP de solo lectura para los totales consolidados de ingresos, egresos y balance.
 * Ruta soportada:
 * - GET /api/finanzas/resumen
 */
public class FinanzasController implements HttpHandler {

    private static final String RUTA_RESUMEN = "/api/finanzas/resumen";

    private final FinanzasService finanzasService;
    private final Gson gson;

    /**
     * Construye el controlador con el servicio y el serializador indicados.
     *
     * @param finanzasService Servicio de cálculos financieros.
     * @param gson            Instancia configurada de Gson.
     * @throws NullPointerException Si alguno de los argumentos es nulo.
     */
    public FinanzasController(FinanzasService finanzasService, Gson gson) {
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
        String path = quitarBarraFinal(exchange.getRequestURI().getPath());

        try {
            if (!RUTA_RESUMEN.equals(path)) {
                HttpUtils.enviarError(exchange, 404, "Ruta no encontrada", gson);
                return;
            }
            if (!"GET".equalsIgnoreCase(method)) {
                HttpUtils.enviarError(exchange, 405, "Método HTTP no permitido para " + RUTA_RESUMEN, gson);
                return;
            }
            obtenerResumen(exchange, idUsuario);
        } catch (IllegalArgumentException e) {
            HttpUtils.enviarError(exchange, 400, e.getMessage(), gson);
        } catch (SQLException e) {
            e.printStackTrace(System.err);
            HttpUtils.enviarError(exchange, 500, "Error de base de datos al procesar la solicitud", gson);
        } catch (Exception e) {
            e.printStackTrace(System.err);
            HttpUtils.enviarError(exchange, 500, "Error interno del servidor", gson);
        }
    }

    private void obtenerResumen(HttpExchange exchange, int idUsuario) throws SQLException, IOException {
        Map<String, String> params = parsearQueryParams(exchange.getRequestURI().getRawQuery());
        String desdeStr = params.get("desde");
        String hastaStr = params.get("hasta");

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

        BigDecimal totalIngresosVentas;
        BigDecimal totalEgresosAlimento;
        int totalKilogramosAlimento;
        BigDecimal totalGastosGenerales;
        BigDecimal totalEgresosVacunacion;
        BigDecimal totalEgresos;
        BigDecimal balanceNeto;

        if (desde != null) {
            totalIngresosVentas = finanzasService.calcularIngresosVentasPorRango(idUsuario, desde, hasta);
            totalEgresosAlimento = finanzasService.calcularEgresosAlimentoPorRango(idUsuario, desde, hasta);
            totalKilogramosAlimento = finanzasService.calcularKilogramosAlimentoPorRango(idUsuario, desde, hasta);
            totalGastosGenerales = finanzasService.calcularGastosGeneralesPorRango(idUsuario, desde, hasta);
            totalEgresosVacunacion = finanzasService.calcularEgresosVacunacionPorRango(idUsuario, desde, hasta);
            totalEgresos = finanzasService.calcularEgresosPorRango(idUsuario, desde, hasta);
            balanceNeto = finanzasService.calcularBalanceNetoPorRango(idUsuario, desde, hasta);
        } else {
            totalIngresosVentas = finanzasService.calcularTotalIngresosVentas(idUsuario);
            totalEgresosAlimento = finanzasService.calcularTotalEgresosAlimento(idUsuario);
            totalKilogramosAlimento = finanzasService.calcularTotalKilogramosAlimento(idUsuario);
            totalGastosGenerales = finanzasService.calcularTotalGastosGenerales(idUsuario);
            totalEgresosVacunacion = finanzasService.calcularTotalEgresosVacunacion(idUsuario);
            totalEgresos = finanzasService.calcularTotalEgresos(idUsuario);
            balanceNeto = finanzasService.calcularBalanceNetoHistorico(idUsuario);
        }

        ResumenFinancieroDTO respuesta = new ResumenFinancieroDTO(
                totalIngresosVentas,
                totalEgresosAlimento,
                totalKilogramosAlimento,
                totalGastosGenerales,
                totalEgresosVacunacion,
                totalEgresos,
                balanceNeto
        );
        HttpUtils.enviarJson(exchange, 200, respuesta, gson);
    }

    private String quitarBarraFinal(String segmento) {
        String resultado = segmento;
        while (resultado.endsWith("/")) {
            resultado = resultado.substring(0, resultado.length() - 1);
        }
        return resultado;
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
