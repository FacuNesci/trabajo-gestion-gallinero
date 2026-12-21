package com.gallinero.repository;

import com.gallinero.dto.BalanceMensualDTO;
import com.gallinero.dto.EgresosAlimentoMensualDTO;
import com.gallinero.dto.EstadoSanitarioLoteDTO;
import com.gallinero.dto.GastosGeneralesMensualDTO;
import com.gallinero.dto.IngresosMensualesDTO;
import com.gallinero.dto.ResumenProductivoLoteDTO;
import com.gallinero.dto.VentasPorTipoMapleDTO;

import java.sql.SQLException;
import java.util.List;

/**
 * Interfaz de acceso a datos para consultar las vistas de reportes del esquema gallinero.
 */
public interface ReporteDAO {

    /**
     * Obtiene el resumen de ingresos agrupado por año y mes.
     *
     * @return Lista de filas de la vista v_ingresos_mensuales.
     * @throws SQLException Si ocurre un error al consultar la base de datos.
     */
    List<IngresosMensualesDTO> listarIngresosMensuales() throws SQLException;

    /**
     * Obtiene el resumen de egresos de alimento agrupado por año y mes.
     *
     * @return Lista de filas de la vista v_egresos_alimento_mensual.
     * @throws SQLException Si ocurre un error al consultar la base de datos.
     */
    List<EgresosAlimentoMensualDTO> listarEgresosAlimentoMensual() throws SQLException;

    /**
     * Obtiene el resumen de gastos generales agrupado por año y mes.
     *
     * @return Lista de filas de la vista v_gastos_generales_mensual.
     * @throws SQLException Si ocurre un error al consultar la base de datos.
     */
    List<GastosGeneralesMensualDTO> listarGastosGeneralesMensual() throws SQLException;

    /**
     * Obtiene el resumen de ventas agrupado por tipo de maple.
     *
     * @return Lista de filas de la vista v_ventas_por_tipo_maple.
     * @throws SQLException Si ocurre un error al consultar la base de datos.
     */
    List<VentasPorTipoMapleDTO> listarVentasPorTipoMaple() throws SQLException;

    /**
     * Obtiene el resumen productivo de cada lote.
     *
     * @return Lista de filas de la vista v_resumen_productivo_por_lote.
     * @throws SQLException Si ocurre un error al consultar la base de datos.
     */
    List<ResumenProductivoLoteDTO> listarResumenProductivoPorLote() throws SQLException;

    /**
     * Obtiene el estado sanitario de cada lote.
     *
     * @return Lista de filas de la vista v_estado_sanitario_lotes.
     * @throws SQLException Si ocurre un error al consultar la base de datos.
     */
    List<EstadoSanitarioLoteDTO> listarEstadoSanitarioLotes() throws SQLException;

    /**
     * Obtiene el balance mensual consolidado.
     *
     * @return Lista de filas de la vista v_balance_mensual.
     * @throws SQLException Si ocurre un error al consultar la base de datos.
     */
    List<BalanceMensualDTO> listarBalanceMensual() throws SQLException;
}
