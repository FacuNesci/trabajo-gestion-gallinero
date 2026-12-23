package com.gallinero.repository;

import com.gallinero.config.DatabaseConfig;
import com.gallinero.model.Produccion;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Implementación JDBC de {@link ProduccionDAO} sobre PostgreSQL.
 * <p>
 * Obtiene las conexiones mediante {@link DatabaseConfig} y administra
 * transacciones explícitas en la inserción. La clave primaria de la tabla es
 * compuesta por {@code fecha_produccion} y {@code nro_lote}. La columna
 * {@code cantidad_maples} puede enviarse en cero para que el trigger
 * {@code trg_produccion_validar} la calcule a partir de los huevos recolectados.
 * Las consultas de lectura utilizan try-with-resources para liberar los recursos
 * JDBC.
 * </p>
 *
 * @see ProduccionDAO
 * @see DatabaseConfig
 */
public class ProduccionDAOjdbc implements ProduccionDAO {

    private static final String COLUMNAS = "fecha_produccion, nro_lote, cantidad_maples, cantidad_huevos, cantidad_jumbo, cantidad_extra, cantidad_grande, cantidad_mediano, cantidad_medianito, cantidad_prepostura";

    /**
     * {@inheritDoc}
     * <p>
     * La inserción se ejecuta dentro de una transacción que se confirma solo si
     * la sentencia finaliza correctamente.
     * </p>
     */
    @Override
    public void insertarProduccion(int idUsuario, Produccion produccion) throws SQLException {
        String insert = "INSERT INTO produccion (id_usuario, " + COLUMNAS + ") VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection connection = DatabaseConfig.getConnection()) {
            connection.setAutoCommit(false);
            try (PreparedStatement ps = connection.prepareStatement(insert)) {
                ps.setInt(1, idUsuario);
                ps.setDate(2, Date.valueOf(produccion.getFechaProduccion()));
                ps.setInt(3, produccion.getNroLote());
                ps.setBigDecimal(4, produccion.getCantidadMaples());
                ps.setInt(5, produccion.getCantidadHuevos());
                ps.setBigDecimal(6, produccion.getMaplesJumbo());
                ps.setBigDecimal(7, produccion.getMaplesExtra());
                ps.setBigDecimal(8, produccion.getMaplesGrande());
                ps.setBigDecimal(9, produccion.getMaplesMediano());
                ps.setBigDecimal(10, produccion.getMaplesMedianito());
                ps.setBigDecimal(11, produccion.getMaplesPrepostura());

                ps.executeUpdate();
                connection.commit();
            } catch (SQLException e) {
                connection.rollback();
                throw e;
            }
        }
    }

    /**
     * Actualiza la recolección diaria de un lote dentro de una transacción explícita.
     *
     * @param idUsuario  Identificador del usuario propietario de la producción.
     * @param produccion Entidad {@link Produccion} con los valores finales a persistir.
     * @throws SQLException Si ocurre un error al actualizar la base de datos.
     */
    @Override
    public void actualizar(int idUsuario, Produccion produccion) throws SQLException {
        String update = "UPDATE produccion SET cantidad_maples = ?, cantidad_huevos = ?, cantidad_jumbo = ?, "
                + "cantidad_extra = ?, cantidad_grande = ?, cantidad_mediano = ?, cantidad_medianito = ?, "
                + "cantidad_prepostura = ? WHERE fecha_produccion = ? AND nro_lote = ? AND id_usuario = ?";

        try (Connection connection = DatabaseConfig.getConnection()) {
            connection.setAutoCommit(false);
            try (PreparedStatement ps = connection.prepareStatement(update)) {
                ps.setBigDecimal(1, produccion.getCantidadMaples());
                ps.setInt(2, produccion.getCantidadHuevos());
                ps.setBigDecimal(3, produccion.getMaplesJumbo());
                ps.setBigDecimal(4, produccion.getMaplesExtra());
                ps.setBigDecimal(5, produccion.getMaplesGrande());
                ps.setBigDecimal(6, produccion.getMaplesMediano());
                ps.setBigDecimal(7, produccion.getMaplesMedianito());
                ps.setBigDecimal(8, produccion.getMaplesPrepostura());
                ps.setDate(9, Date.valueOf(produccion.getFechaProduccion()));
                ps.setInt(10, produccion.getNroLote());
                ps.setInt(11, idUsuario);

                int filasAfectadas = ps.executeUpdate();
                if (filasAfectadas == 0) {
                    connection.rollback();
                    throw new SQLException("No existe una producción registrada para ese lote en la fecha indicada.");
                }
                connection.commit();
            } catch (SQLException e) {
                connection.rollback();
                throw e;
            }
        }
    }

    /**
     * {@inheritDoc}
     * <p>
     * Devuelve {@link Optional#empty()} cuando no existe una producción cargada
     * para la fecha y el lote indicados.
     * </p>
     */
    @Override
    public Optional<Produccion> buscarPorFechaYLote(int idUsuario, LocalDate fecha, int nroLote) throws SQLException {
        String query = "SELECT " + COLUMNAS + " FROM produccion "
                + "WHERE fecha_produccion = ? AND nro_lote = ? AND id_usuario = ?";

        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement ps = connection.prepareStatement(query)) {

            ps.setDate(1, Date.valueOf(fecha));
            ps.setInt(2, nroLote);
            ps.setInt(3, idUsuario);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapearProduccion(rs));
                }
            }
        }
        return Optional.empty();
    }

    /**
     * {@inheritDoc}
     * <p>
     * El orden descendente por {@code fecha_produccion} deja primero las jornadas
     * más recientes.
     * </p>
     */
    @Override
    public List<Produccion> listarTodas(int idUsuario) throws SQLException {
        List<Produccion> lista = new ArrayList<>();
        String query = "SELECT " + COLUMNAS + " FROM produccion "
                + "WHERE id_usuario = ? ORDER BY fecha_produccion DESC, nro_lote ASC";

        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement ps = connection.prepareStatement(query)) {

            ps.setInt(1, idUsuario);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapearProduccion(rs));
                }
            }
        }
        return lista;
    }

    /**
     * {@inheritDoc}
     * <p>
     * El rango es inclusivo en ambos extremos y se ordena de forma ascendente por
     * fecha.
     * </p>
     */
    @Override
    public List<Produccion> listarPorRangoFechas(int idUsuario, LocalDate fechaDesde, LocalDate fechaHasta) throws SQLException {
        List<Produccion> lista = new ArrayList<>();
        String query = "SELECT " + COLUMNAS + " FROM produccion "
                + "WHERE fecha_produccion BETWEEN ? AND ? AND id_usuario = ? "
                + "ORDER BY fecha_produccion ASC, nro_lote ASC";

        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement ps = connection.prepareStatement(query)) {

            ps.setDate(1, Date.valueOf(fechaDesde));
            ps.setDate(2, Date.valueOf(fechaHasta));
            ps.setInt(3, idUsuario);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapearProduccion(rs));
                }
            }
        }
        return lista;
    }

    /**
     * {@inheritDoc}
     * <p>
     * Las jornadas más recientes del lote aparecen primero.
     * </p>
     */
    @Override
    public List<Produccion> listarPorLote(int idUsuario, int nroLote) throws SQLException {
        List<Produccion> lista = new ArrayList<>();
        String query = "SELECT " + COLUMNAS + " FROM produccion "
                + "WHERE nro_lote = ? AND id_usuario = ? ORDER BY fecha_produccion DESC";

        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement ps = connection.prepareStatement(query)) {

            ps.setInt(1, nroLote);
            ps.setInt(2, idUsuario);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapearProduccion(rs));
                }
            }
        }
        return lista;
    }

    /**
     * {@inheritDoc}
     * <p>
     * El rango es inclusivo en ambos extremos y se ordena de forma ascendente por
     * fecha.
     * </p>
     */
    @Override
    public List<Produccion> listarPorLoteYRangoFechas(int idUsuario, int nroLote, LocalDate fechaDesde, LocalDate fechaHasta)
            throws SQLException {
        List<Produccion> lista = new ArrayList<>();
        String query = "SELECT " + COLUMNAS + " FROM produccion "
                + "WHERE nro_lote = ? AND fecha_produccion BETWEEN ? AND ? AND id_usuario = ? "
                + "ORDER BY fecha_produccion ASC";

        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement ps = connection.prepareStatement(query)) {

            ps.setInt(1, nroLote);
            ps.setDate(2, Date.valueOf(fechaDesde));
            ps.setDate(3, Date.valueOf(fechaHasta));
            ps.setInt(4, idUsuario);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapearProduccion(rs));
                }
            }
        }
        return lista;
    }

    /**
     * {@inheritDoc}
     * <p>
     * Ante empates en {@code cantidad_huevos} prioriza la fecha más reciente.
     * </p>
     */
    @Override
    public Optional<Produccion> obtenerMayorProduccion(int idUsuario, int nroLote) throws SQLException {
        String query = "SELECT " + COLUMNAS + " FROM produccion "
                + "WHERE nro_lote = ? AND id_usuario = ? "
                + "ORDER BY cantidad_huevos DESC, fecha_produccion DESC LIMIT 1";

        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement ps = connection.prepareStatement(query)) {

            ps.setInt(1, nroLote);
            ps.setInt(2, idUsuario);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapearProduccion(rs));
                }
            }
        }
        return Optional.empty();
    }

    /**
     * {@inheritDoc}
     * <p>
     * Ante empates en {@code cantidad_huevos} prioriza la fecha más reciente.
     * </p>
     */
    @Override
    public Optional<Produccion> obtenerMenorProduccion(int idUsuario, int nroLote) throws SQLException {
        String query = "SELECT " + COLUMNAS + " FROM produccion "
                + "WHERE nro_lote = ? AND id_usuario = ? "
                + "ORDER BY cantidad_huevos ASC, fecha_produccion DESC LIMIT 1";

        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement ps = connection.prepareStatement(query)) {

            ps.setInt(1, nroLote);
            ps.setInt(2, idUsuario);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapearProduccion(rs));
                }
            }
        }
        return Optional.empty();
    }

    /**
     * Convierte la fila actual del {@link ResultSet} en una entidad {@link Produccion}.
     *
     * @param rs Resultado posicionado en la fila a mapear.
     * @return Instancia de {@link Produccion} con los valores de la fila.
     * @throws SQLException Si ocurre un error al leer alguna columna.
     */
    private Produccion mapearProduccion(ResultSet rs) throws SQLException {
        Date sqlDate = rs.getDate("fecha_produccion");
        LocalDate fechaProduccion = (sqlDate != null) ? sqlDate.toLocalDate() : null;
        int nroLote = rs.getInt("nro_lote");
        BigDecimal cantidadMaples = rs.getBigDecimal("cantidad_maples");
        int cantidadHuevos = rs.getInt("cantidad_huevos");
        BigDecimal maplesJumbo = rs.getBigDecimal("cantidad_jumbo");
        BigDecimal maplesExtra = rs.getBigDecimal("cantidad_extra");
        BigDecimal maplesGrande = rs.getBigDecimal("cantidad_grande");
        BigDecimal maplesMediano = rs.getBigDecimal("cantidad_mediano");
        BigDecimal maplesMedianito = rs.getBigDecimal("cantidad_medianito");
        BigDecimal maplesPrepostura = rs.getBigDecimal("cantidad_prepostura");

        return new Produccion(
                fechaProduccion,
                nroLote,
                cantidadMaples,
                cantidadHuevos,
                maplesJumbo,
                maplesExtra,
                maplesGrande,
                maplesMediano,
                maplesMedianito,
                maplesPrepostura
        );
    }
}
