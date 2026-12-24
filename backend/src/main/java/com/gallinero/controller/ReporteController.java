package com.gallinero.controller;

import com.gallinero.dto.BalanceMensualDTO;
import com.gallinero.dto.EgresosAlimentoMensualDTO;
import com.gallinero.dto.EstadoSanitarioLoteDTO;
import com.gallinero.dto.GastosGeneralesMensualDTO;
import com.gallinero.dto.IngresosMensualesDTO;
import com.gallinero.dto.ResumenProductivoLoteDTO;
import com.gallinero.dto.VentasPorTipoMapleDTO;
import com.gallinero.service.ReporteService;
import com.gallinero.util.HttpUtils;
import com.google.gson.Gson;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import java.util.Objects;

/**
 * Controlador HTTP de solo lectura para las vistas de reportes.
 * Rutas soportadas:
 * - GET /api/reportes/ingresos-mensuales
 * - GET /api/reportes/egresos-alimento
 * - GET /api/reportes/gastos-generales
 * - GET /api/reportes/ventas-por-maple
 * - GET /api/reportes/resumen-productivo-lotes
 * - GET /api/reportes/estado-sanitario-lotes
 * - GET /api/reportes/balance-mensual
 */
public class ReporteController implements HttpHandler {

    private static final String RUTA_BASE = "/api/reportes";
    private static final String PREFIJO_SUBRUTAS = RUTA_BASE + "/";

    private static final String SUBRUTA_INGRESOS_MENSUALES = "ingresos-mensuales";
    private static final String SUBRUTA_EGRESOS_ALIMENTO = "egresos-alimento";
    private static final String SUBRUTA_GASTOS_GENERALES = "gastos-generales";
    private static final String SUBRUTA_VENTAS_POR_MAPLE = "ventas-por-maple";
    private static final String SUBRUTA_RESUMEN_PRODUCTIVO_LOTES = "resumen-productivo-lotes";
    private static final String SUBRUTA_ESTADO_SANITARIO_LOTES = "estado-sanitario-lotes";
    private static final String SUBRUTA_BALANCE_MENSUAL = "balance-mensual";

    private final ReporteService reporteService;
    private final Gson gson;

    /**
     * Construye el controlador con el servicio y el serializador indicados.
     *
     * @param reporteService Servicio de consulta de reportes.
     * @param gson           Instancia configurada de Gson.
     * @throws NullPointerException Si alguno de los argumentos es nulo.
     */
    public ReporteController(ReporteService reporteService, Gson gson) {
        this.reporteService = Objects.requireNonNull(reporteService, "reporteService no puede ser nulo");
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
            if (!path.startsWith(PREFIJO_SUBRUTAS)) {
                HttpUtils.enviarError(exchange, 404, "Ruta no encontrada", gson);
                return;
            }

            String subruta = quitarBarraFinal(path.substring(PREFIJO_SUBRUTAS.length()));

            if (SUBRUTA_INGRESOS_MENSUALES.equals(subruta)) {
                if (!validarGet(exchange, method, SUBRUTA_INGRESOS_MENSUALES)) {
                    return;
                }
                listarIngresosMensuales(exchange, idUsuario);
                return;
            }

            if (SUBRUTA_EGRESOS_ALIMENTO.equals(subruta)) {
                if (!validarGet(exchange, method, SUBRUTA_EGRESOS_ALIMENTO)) {
                    return;
                }
                listarEgresosAlimento(exchange, idUsuario);
                return;
            }

            if (SUBRUTA_GASTOS_GENERALES.equals(subruta)) {
                if (!validarGet(exchange, method, SUBRUTA_GASTOS_GENERALES)) {
                    return;
                }
                listarGastosGenerales(exchange, idUsuario);
                return;
            }

            if (SUBRUTA_VENTAS_POR_MAPLE.equals(subruta)) {
                if (!validarGet(exchange, method, SUBRUTA_VENTAS_POR_MAPLE)) {
                    return;
                }
                listarVentasPorMaple(exchange, idUsuario);
                return;
            }

            if (SUBRUTA_RESUMEN_PRODUCTIVO_LOTES.equals(subruta)) {
                if (!validarGet(exchange, method, SUBRUTA_RESUMEN_PRODUCTIVO_LOTES)) {
                    return;
                }
                listarResumenProductivoLotes(exchange, idUsuario);
                return;
            }

            if (SUBRUTA_ESTADO_SANITARIO_LOTES.equals(subruta)) {
                if (!validarGet(exchange, method, SUBRUTA_ESTADO_SANITARIO_LOTES)) {
                    return;
                }
                listarEstadoSanitarioLotes(exchange, idUsuario);
                return;
            }

            if (SUBRUTA_BALANCE_MENSUAL.equals(subruta)) {
                if (!validarGet(exchange, method, SUBRUTA_BALANCE_MENSUAL)) {
                    return;
                }
                listarBalanceMensual(exchange, idUsuario);
                return;
            }

            HttpUtils.enviarError(exchange, 404, "Ruta no encontrada", gson);
        } catch (SQLException e) {
            e.printStackTrace(System.err);
            HttpUtils.enviarError(exchange, 500, "Error de base de datos al procesar la solicitud", gson);
        } catch (Exception e) {
            e.printStackTrace(System.err);
            HttpUtils.enviarError(exchange, 500, "Error interno del servidor", gson);
        }
    }

    private boolean validarGet(HttpExchange exchange, String method, String subruta) throws IOException {
        if ("GET".equalsIgnoreCase(method)) {
            return true;
        }
        HttpUtils.enviarError(exchange, 405, "Método HTTP no permitido para " + PREFIJO_SUBRUTAS + subruta, gson);
        return false;
    }

    private String quitarBarraFinal(String segmento) {
        String resultado = segmento;
        while (resultado.endsWith("/")) {
            resultado = resultado.substring(0, resultado.length() - 1);
        }
        return resultado;
    }

    private void listarIngresosMensuales(HttpExchange exchange, int idUsuario) throws SQLException, IOException {
        List<IngresosMensualesDTO> respuesta = reporteService.listarIngresosMensuales(idUsuario);
        HttpUtils.enviarJson(exchange, 200, respuesta, gson);
    }

    private void listarEgresosAlimento(HttpExchange exchange, int idUsuario) throws SQLException, IOException {
        List<EgresosAlimentoMensualDTO> respuesta = reporteService.listarEgresosAlimentoMensual(idUsuario);
        HttpUtils.enviarJson(exchange, 200, respuesta, gson);
    }

    private void listarGastosGenerales(HttpExchange exchange, int idUsuario) throws SQLException, IOException {
        List<GastosGeneralesMensualDTO> respuesta = reporteService.listarGastosGeneralesMensual(idUsuario);
        HttpUtils.enviarJson(exchange, 200, respuesta, gson);
    }

    private void listarVentasPorMaple(HttpExchange exchange, int idUsuario) throws SQLException, IOException {
        List<VentasPorTipoMapleDTO> respuesta = reporteService.listarVentasPorTipoMaple(idUsuario);
        HttpUtils.enviarJson(exchange, 200, respuesta, gson);
    }

    private void listarResumenProductivoLotes(HttpExchange exchange, int idUsuario) throws SQLException, IOException {
        List<ResumenProductivoLoteDTO> respuesta = reporteService.listarResumenProductivoPorLote(idUsuario);
        HttpUtils.enviarJson(exchange, 200, respuesta, gson);
    }

    private void listarEstadoSanitarioLotes(HttpExchange exchange, int idUsuario) throws SQLException, IOException {
        List<EstadoSanitarioLoteDTO> respuesta = reporteService.listarEstadoSanitarioLotes(idUsuario);
        HttpUtils.enviarJson(exchange, 200, respuesta, gson);
    }

    private void listarBalanceMensual(HttpExchange exchange, int idUsuario) throws SQLException, IOException {
        List<BalanceMensualDTO> respuesta = reporteService.listarBalanceMensual(idUsuario);
        HttpUtils.enviarJson(exchange, 200, respuesta, gson);
    }
}
