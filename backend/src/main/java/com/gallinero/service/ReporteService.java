package com.gallinero.service;

import com.gallinero.dto.BalanceMensualDTO;
import com.gallinero.dto.EgresosAlimentoMensualDTO;
import com.gallinero.dto.EstadoSanitarioLoteDTO;
import com.gallinero.dto.GastosGeneralesMensualDTO;
import com.gallinero.dto.IngresosMensualesDTO;
import com.gallinero.dto.ResumenProductivoLoteDTO;
import com.gallinero.dto.VentasPorTipoMapleDTO;
import com.gallinero.repository.ReporteDAO;

import java.sql.SQLException;
import java.util.List;
import java.util.Objects;

/**
 * Servicio de solo lectura para exponer las vistas de reportes del esquema gallinero.
 */
public class ReporteService {

    private final ReporteDAO reporteDAO;

    /**
     * Construye el servicio con el DAO de reportes indicado.
     *
     * @param reporteDAO DAO utilizado para consultar las vistas.
     * @throws NullPointerException Si el DAO recibido es nulo.
     */
    public ReporteService(ReporteDAO reporteDAO) {
        this.reporteDAO = Objects.requireNonNull(reporteDAO, "reporteDAO no puede ser nulo");
    }

    /**
     * Obtiene el resumen de ingresos mensuales.
     *
     * @param idUsuario Identificador del usuario propietario de los datos.
     * @return Lista de ingresos agrupados por año y mes.
     * @throws SQLException Si ocurre un error al consultar la base de datos.
     */
    public List<IngresosMensualesDTO> listarIngresosMensuales(int idUsuario) throws SQLException {
        return reporteDAO.listarIngresosMensuales(idUsuario);
    }

    /**
     * Obtiene el resumen de egresos de alimento mensuales.
     *
     * @param idUsuario Identificador del usuario propietario de los datos.
     * @return Lista de egresos de alimento agrupados por año y mes.
     * @throws SQLException Si ocurre un error al consultar la base de datos.
     */
    public List<EgresosAlimentoMensualDTO> listarEgresosAlimentoMensual(int idUsuario) throws SQLException {
        return reporteDAO.listarEgresosAlimentoMensual(idUsuario);
    }

    /**
     * Obtiene el resumen de gastos generales mensuales.
     *
     * @param idUsuario Identificador del usuario propietario de los datos.
     * @return Lista de gastos generales agrupados por año y mes.
     * @throws SQLException Si ocurre un error al consultar la base de datos.
     */
    public List<GastosGeneralesMensualDTO> listarGastosGeneralesMensual(int idUsuario) throws SQLException {
        return reporteDAO.listarGastosGeneralesMensual(idUsuario);
    }

    /**
     * Obtiene el resumen de ventas por tipo de maple.
     *
     * @param idUsuario Identificador del usuario propietario de los datos.
     * @return Lista de ventas agrupadas por tipo de maple.
     * @throws SQLException Si ocurre un error al consultar la base de datos.
     */
    public List<VentasPorTipoMapleDTO> listarVentasPorTipoMaple(int idUsuario) throws SQLException {
        return reporteDAO.listarVentasPorTipoMaple(idUsuario);
    }

    /**
     * Obtiene el resumen productivo por lote.
     *
     * @param idUsuario Identificador del usuario propietario de los datos.
     * @return Lista de resúmenes productivos de los lotes.
     * @throws SQLException Si ocurre un error al consultar la base de datos.
     */
    public List<ResumenProductivoLoteDTO> listarResumenProductivoPorLote(int idUsuario) throws SQLException {
        return reporteDAO.listarResumenProductivoPorLote(idUsuario);
    }

    /**
     * Obtiene el estado sanitario de los lotes.
     *
     * @param idUsuario Identificador del usuario propietario de los datos.
     * @return Lista de estados sanitarios de los lotes.
     * @throws SQLException Si ocurre un error al consultar la base de datos.
     */
    public List<EstadoSanitarioLoteDTO> listarEstadoSanitarioLotes(int idUsuario) throws SQLException {
        return reporteDAO.listarEstadoSanitarioLotes(idUsuario);
    }

    /**
     * Obtiene el balance mensual consolidado.
     *
     * @param idUsuario Identificador del usuario propietario de los datos.
     * @return Lista de balances agrupados por año y mes.
     * @throws SQLException Si ocurre un error al consultar la base de datos.
     */
    public List<BalanceMensualDTO> listarBalanceMensual(int idUsuario) throws SQLException {
        return reporteDAO.listarBalanceMensual(idUsuario);
    }
}
