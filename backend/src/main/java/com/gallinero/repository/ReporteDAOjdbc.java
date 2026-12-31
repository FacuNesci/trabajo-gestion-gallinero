package com.gallinero.repository;

import com.gallinero.config.DatabaseConfig;
import com.gallinero.dto.BalanceMensualDTO;
import com.gallinero.dto.EgresosAlimentoMensualDTO;
import com.gallinero.dto.EstadoSanitarioLoteDTO;
import com.gallinero.dto.GastosGeneralesMensualDTO;
import com.gallinero.dto.IngresosMensualesDTO;
import com.gallinero.dto.ResumenProductivoLoteDTO;
import com.gallinero.dto.VentasPorTipoMapleDTO;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;

/**
 * Implementación JDBC de ReporteDAO sobre PostgreSQL.
 * Obtiene las conexiones mediante DatabaseConfig y utiliza try-with-resources en todas las consultas.
 * Los nombres de columna leídos del ResultSet coinciden exactamente con los definidos en las vistas.
 */
public class ReporteDAOjdbc implements ReporteDAO {

    private static final String SQL_INGRESOS_MENSUALES = "SELECT anio, mes, cantidad_pedidos, total_ingresos, total_maples "
            + "FROM gallinero.v_ingresos_mensuales WHERE id_usuario = ? ORDER BY anio, mes";

    private static final String SQL_EGRESOS_ALIMENTO_MENSUAL = "SELECT anio, mes, cantidad_compras, suma_bolsas, precio_alimentos "
            + "FROM gallinero.v_egresos_alimento_mensual WHERE id_usuario = ? ORDER BY anio, mes";

    private static final String SQL_GASTOS_GENERALES_MENSUAL = "SELECT anio, mes, cantidad_registros, total_gastado "
            + "FROM gallinero.v_gastos_generales_mensual WHERE id_usuario = ? ORDER BY anio, mes";

    private static final String SQL_VENTAS_POR_TIPO_MAPLE = "SELECT tipo_maple_pedido, cantidad_pedidos, total_maples, ingreso_total "
            + "FROM gallinero.v_ventas_por_tipo_maple WHERE id_usuario = ? ORDER BY tipo_maple_pedido";

    private static final String SQL_RESUMEN_PRODUCTIVO_POR_LOTE = "SELECT nro_lote, fecha_nacimiento, raza, "
            + "cantidad_gallinas_inicial, cant_gallinas_actual, cant_registrados, cant_huvos, cant_maples, promedio_huevos "
            + "FROM gallinero.v_resumen_productivo_por_lote WHERE id_usuario = ? ORDER BY nro_lote";

    private static final String SQL_ESTADO_SANITARIO_LOTES = "SELECT nro_lote, cantidad_gallinas_inicial, "
            + "cant_gallinas_actual, eventos_baja, total_bajas "
            + "FROM gallinero.v_estado_sanitario_lotes WHERE id_usuario = ? ORDER BY nro_lote";

    private static final String SQL_BALANCE_MENSUAL = "SELECT anio, mes, total_ingresos, total_alimento, "
            + "total_gastos_generales, total_vacunacion, balance_neto "
            + "FROM gallinero.v_balance_mensual WHERE id_usuario = ? ORDER BY anio, mes";

    /**
     * {@inheritDoc}
     */
    @Override
    public List<IngresosMensualesDTO> listarIngresosMensuales(int idUsuario) throws SQLException {
        List<IngresosMensualesDTO> lista = new LinkedList<IngresosMensualesDTO>();

        try (Connection conexion = DatabaseConfig.getConnection();
             PreparedStatement ps = conexion.prepareStatement(SQL_INGRESOS_MENSUALES)) {
            ps.setInt(1, idUsuario);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapearIngresosMensuales(rs));
                }
            }
        }
        return lista;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public List<EgresosAlimentoMensualDTO> listarEgresosAlimentoMensual(int idUsuario) throws SQLException {
        List<EgresosAlimentoMensualDTO> lista = new LinkedList<EgresosAlimentoMensualDTO>();

        try (Connection conexion = DatabaseConfig.getConnection();
             PreparedStatement ps = conexion.prepareStatement(SQL_EGRESOS_ALIMENTO_MENSUAL)) {
            ps.setInt(1, idUsuario);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapearEgresosAlimentoMensual(rs));
                }
            }
        }
        return lista;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public List<GastosGeneralesMensualDTO> listarGastosGeneralesMensual(int idUsuario) throws SQLException {
        List<GastosGeneralesMensualDTO> lista = new LinkedList<GastosGeneralesMensualDTO>();

        try (Connection conexion = DatabaseConfig.getConnection();
             PreparedStatement ps = conexion.prepareStatement(SQL_GASTOS_GENERALES_MENSUAL)) {
            ps.setInt(1, idUsuario);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapearGastosGeneralesMensual(rs));
                }
            }
        }
        return lista;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public List<VentasPorTipoMapleDTO> listarVentasPorTipoMaple(int idUsuario) throws SQLException {
        List<VentasPorTipoMapleDTO> lista = new LinkedList<VentasPorTipoMapleDTO>();

        try (Connection conexion = DatabaseConfig.getConnection();
             PreparedStatement ps = conexion.prepareStatement(SQL_VENTAS_POR_TIPO_MAPLE)) {
            ps.setInt(1, idUsuario);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapearVentasPorTipoMaple(rs));
                }
            }
        }
        return lista;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public List<ResumenProductivoLoteDTO> listarResumenProductivoPorLote(int idUsuario) throws SQLException {
        List<ResumenProductivoLoteDTO> lista = new LinkedList<ResumenProductivoLoteDTO>();

        try (Connection conexion = DatabaseConfig.getConnection();
             PreparedStatement ps = conexion.prepareStatement(SQL_RESUMEN_PRODUCTIVO_POR_LOTE)) {
            ps.setInt(1, idUsuario);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapearResumenProductivoLote(rs));
                }
            }
        }
        return lista;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public List<EstadoSanitarioLoteDTO> listarEstadoSanitarioLotes(int idUsuario) throws SQLException {
        List<EstadoSanitarioLoteDTO> lista = new LinkedList<EstadoSanitarioLoteDTO>();

        try (Connection conexion = DatabaseConfig.getConnection();
             PreparedStatement ps = conexion.prepareStatement(SQL_ESTADO_SANITARIO_LOTES)) {
            ps.setInt(1, idUsuario);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapearEstadoSanitarioLote(rs));
                }
            }
        }
        return lista;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public List<BalanceMensualDTO> listarBalanceMensual(int idUsuario) throws SQLException {
        List<BalanceMensualDTO> lista = new LinkedList<BalanceMensualDTO>();

        try (Connection conexion = DatabaseConfig.getConnection();
             PreparedStatement ps = conexion.prepareStatement(SQL_BALANCE_MENSUAL)) {
            ps.setInt(1, idUsuario);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapearBalanceMensual(rs));
                }
            }
        }
        return lista;
    }

    private IngresosMensualesDTO mapearIngresosMensuales(ResultSet rs) throws SQLException {
        Integer anio = obtenerEntero(rs, "anio");
        Integer mes = obtenerEntero(rs, "mes");
        Integer cantidadPedidos = obtenerEntero(rs, "cantidad_pedidos");
        BigDecimal totalIngresos = rs.getBigDecimal("total_ingresos");
        BigDecimal totalMaples = rs.getBigDecimal("total_maples");

        return new IngresosMensualesDTO(anio, mes, cantidadPedidos, totalIngresos, totalMaples);
    }

    private EgresosAlimentoMensualDTO mapearEgresosAlimentoMensual(ResultSet rs) throws SQLException {
        Integer anio = obtenerEntero(rs, "anio");
        Integer mes = obtenerEntero(rs, "mes");
        Integer cantidadCompras = obtenerEntero(rs, "cantidad_compras");
        Integer sumaBolsas = obtenerEntero(rs, "suma_bolsas");
        BigDecimal precioAlimentos = rs.getBigDecimal("precio_alimentos");

        return new EgresosAlimentoMensualDTO(anio, mes, cantidadCompras, sumaBolsas, precioAlimentos);
    }

    private GastosGeneralesMensualDTO mapearGastosGeneralesMensual(ResultSet rs) throws SQLException {
        Integer anio = obtenerEntero(rs, "anio");
        Integer mes = obtenerEntero(rs, "mes");
        Integer cantidadRegistros = obtenerEntero(rs, "cantidad_registros");
        BigDecimal totalGastado = rs.getBigDecimal("total_gastado");

        return new GastosGeneralesMensualDTO(anio, mes, cantidadRegistros, totalGastado);
    }

    private VentasPorTipoMapleDTO mapearVentasPorTipoMaple(ResultSet rs) throws SQLException {
        String tipoMaplePedido = rs.getString("tipo_maple_pedido");
        Integer cantidadPedidos = obtenerEntero(rs, "cantidad_pedidos");
        BigDecimal totalMaples = rs.getBigDecimal("total_maples");
        BigDecimal ingresoTotal = rs.getBigDecimal("ingreso_total");

        return new VentasPorTipoMapleDTO(tipoMaplePedido, cantidadPedidos, totalMaples, ingresoTotal);
    }

    private ResumenProductivoLoteDTO mapearResumenProductivoLote(ResultSet rs) throws SQLException {
        Integer nroLote = obtenerEntero(rs, "nro_lote");
        LocalDate fechaNacimiento = obtenerFecha(rs, "fecha_nacimiento");
        String raza = rs.getString("raza");
        Integer cantidadGallinasInicial = obtenerEntero(rs, "cantidad_gallinas_inicial");
        Integer cantGallinasActual = obtenerEntero(rs, "cant_gallinas_actual");
        Integer cantRegistrados = obtenerEntero(rs, "cant_registrados");
        Integer cantHuvos = obtenerEntero(rs, "cant_huvos");
        BigDecimal cantMaples = rs.getBigDecimal("cant_maples");
        BigDecimal promedioHuevos = rs.getBigDecimal("promedio_huevos");

        return new ResumenProductivoLoteDTO(nroLote, fechaNacimiento, raza, cantidadGallinasInicial,
                cantGallinasActual, cantRegistrados, cantHuvos, cantMaples, promedioHuevos);
    }

    private EstadoSanitarioLoteDTO mapearEstadoSanitarioLote(ResultSet rs) throws SQLException {
        Integer nroLote = obtenerEntero(rs, "nro_lote");
        Integer cantidadGallinasInicial = obtenerEntero(rs, "cantidad_gallinas_inicial");
        Integer cantGallinasActual = obtenerEntero(rs, "cant_gallinas_actual");
        Integer eventosBaja = obtenerEntero(rs, "eventos_baja");
        Integer totalBajas = obtenerEntero(rs, "total_bajas");

        return new EstadoSanitarioLoteDTO(nroLote, cantidadGallinasInicial,
                cantGallinasActual, eventosBaja, totalBajas);
    }

    private BalanceMensualDTO mapearBalanceMensual(ResultSet rs) throws SQLException {
        Integer anio = obtenerEntero(rs, "anio");
        Integer mes = obtenerEntero(rs, "mes");
        BigDecimal totalIngresos = rs.getBigDecimal("total_ingresos");
        BigDecimal totalAlimento = rs.getBigDecimal("total_alimento");
        BigDecimal totalGastosGenerales = rs.getBigDecimal("total_gastos_generales");
        BigDecimal totalVacunacion = rs.getBigDecimal("total_vacunacion");
        BigDecimal balanceNeto = rs.getBigDecimal("balance_neto");

        return new BalanceMensualDTO(anio, mes, totalIngresos, totalAlimento, totalGastosGenerales,
                totalVacunacion, balanceNeto);
    }

    private Integer obtenerEntero(ResultSet rs, String columna) throws SQLException {
        int valor = rs.getInt(columna);
        if (rs.wasNull()) {
            return null;
        }
        return Integer.valueOf(valor);
    }

    private LocalDate obtenerFecha(ResultSet rs, String columna) throws SQLException {
        Date fecha = rs.getDate(columna);
        if (fecha == null) {
            return null;
        }
        return fecha.toLocalDate();
    }
}
