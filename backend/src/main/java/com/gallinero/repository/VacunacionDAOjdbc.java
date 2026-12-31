package com.gallinero.repository;

import com.gallinero.config.DatabaseConfig;
import com.gallinero.model.Vacunacion;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;
import java.util.Optional;

/**
 * Implementación JDBC de {@link VacunacionDAO} sobre PostgreSQL.
 * <p>
 * Obtiene las conexiones mediante {@link DatabaseConfig} y administra
 * transacciones explícitas en la inserción. La clave primaria {@code id_vacunacion}
 * es autogenerada por la base de datos y se recupera tras ejecutar el
 * {@code INSERT}. Las columnas {@code dosis_o_via}, {@code proxima_fecha} y
 * {@code observaciones} admiten valores {@code NULL}. Las consultas de lectura
 * utilizan try-with-resources para liberar los recursos JDBC.
 * </p>
 *
 * @see VacunacionDAO
 * @see DatabaseConfig
 */
public class VacunacionDAOjdbc implements VacunacionDAO {

    private static final String COLUMNAS = "id_vacunacion, nro_lote, fecha_vacunacion, "
            + "tipo_vacuna, dosis_o_via, proxima_fecha, observaciones, monto";

    /**
     * {@inheritDoc}
     * <p>
     * La inserción se ejecuta dentro de una transacción que se confirma solo si
     * la sentencia finaliza correctamente. Tras insertar, asigna el identificador
     * autogenerado al objeto {@link Vacunacion} recibido.
     * </p>
     */
    @Override
    public void insertarVacunacion(int idUsuario, Vacunacion vacunacion) throws SQLException {
        String insert = "INSERT INTO gallinero.vacunacion "
                + "(id_usuario, nro_lote, fecha_vacunacion, tipo_vacuna, dosis_o_via, proxima_fecha, observaciones, monto) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conexion = DatabaseConfig.getConnection()) {
            conexion.setAutoCommit(false);
            try (PreparedStatement ps = conexion.prepareStatement(insert, Statement.RETURN_GENERATED_KEYS)) {
                ps.setInt(1, idUsuario);
                ps.setInt(2, vacunacion.getNroLote());
                ps.setDate(3, Date.valueOf(vacunacion.getFechaVacunacion()));
                ps.setString(4, vacunacion.getTipoVacuna());
                ps.setString(5, vacunacion.getDosisOVia());

                if (vacunacion.getProximaFecha() != null) {
                    ps.setDate(6, Date.valueOf(vacunacion.getProximaFecha()));
                } else {
                    ps.setNull(6, Types.DATE);
                }

                ps.setString(7, vacunacion.getObservaciones());

                BigDecimal monto = vacunacion.getMonto();
                if (monto == null) {
                    monto = BigDecimal.ZERO;
                    vacunacion.setMonto(monto);
                }
                ps.setBigDecimal(8, monto);

                ps.executeUpdate();

                try (ResultSet generatedKeys = ps.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        vacunacion.setIdVacunacion(generatedKeys.getInt(1));
                    }
                }

                conexion.commit();
            } catch (SQLException e) {
                conexion.rollback();
                throw e;
            }
        }
    }

    /**
     * Actualiza una vacunación existente dentro de una transacción explícita.
     *
     * @param idUsuario  Identificador del usuario propietario de la vacunación.
     * @param vacunacion Entidad {@link Vacunacion} con los valores finales a persistir.
     * @throws SQLException Si ocurre un error al actualizar la base de datos.
     */
    @Override
    public void actualizar(int idUsuario, Vacunacion vacunacion) throws SQLException {
        String update = "UPDATE gallinero.vacunacion SET nro_lote = ?, fecha_vacunacion = ?, tipo_vacuna = ?, "
                + "dosis_o_via = ?, proxima_fecha = ?, observaciones = ?, monto = ? "
                + "WHERE id_vacunacion = ? AND id_usuario = ?";

        try (Connection conexion = DatabaseConfig.getConnection()) {
            conexion.setAutoCommit(false);
            try (PreparedStatement ps = conexion.prepareStatement(update)) {
                ps.setInt(1, vacunacion.getNroLote());
                ps.setDate(2, Date.valueOf(vacunacion.getFechaVacunacion()));
                ps.setString(3, vacunacion.getTipoVacuna());
                ps.setString(4, vacunacion.getDosisOVia());
                if (vacunacion.getProximaFecha() != null) {
                    ps.setDate(5, Date.valueOf(vacunacion.getProximaFecha()));
                } else {
                    ps.setNull(5, Types.DATE);
                }
                ps.setString(6, vacunacion.getObservaciones());
                BigDecimal monto = vacunacion.getMonto();
                if (monto == null) {
                    monto = BigDecimal.ZERO;
                    vacunacion.setMonto(monto);
                }
                ps.setBigDecimal(7, monto);
                ps.setInt(8, vacunacion.getIdVacunacion());
                ps.setInt(9, idUsuario);

                int filasAfectadas = ps.executeUpdate();
                if (filasAfectadas == 0) {
                    conexion.rollback();
                    throw new SQLException("No existe una vacunación registrada con el ID: " + vacunacion.getIdVacunacion());
                }
                conexion.commit();
            } catch (SQLException e) {
                conexion.rollback();
                throw e;
            }
        }
    }

    /**
     * {@inheritDoc}
     * <p>
     * Devuelve {@link Optional#empty()} cuando no existe un registro sanitario
     * con el identificador indicado.
     * </p>
     */
    @Override
    public Optional<Vacunacion> buscarPorId(int idUsuario, int idVacunacion) throws SQLException {
        String query = "SELECT " + COLUMNAS + " FROM gallinero.vacunacion "
                + "WHERE id_vacunacion = ? AND id_usuario = ?";

        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement ps = connection.prepareStatement(query)) {

            ps.setInt(1, idVacunacion);
            ps.setInt(2, idUsuario);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapearVacunacion(rs));
                }
            }
        }
        return Optional.empty();
    }

    /**
     * {@inheritDoc}
     * <p>
     * El orden descendente por {@code fecha_vacunacion} deja primero las
     * aplicaciones más recientes del lote.
     * </p>
     */
    @Override
    public List<Vacunacion> listarPorLote(int idUsuario, int nroLote) throws SQLException {
        List<Vacunacion> lista = new LinkedList<>();
        String query = "SELECT " + COLUMNAS + " FROM gallinero.vacunacion "
                + "WHERE nro_lote = ? AND id_usuario = ? ORDER BY fecha_vacunacion DESC";

        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement ps = connection.prepareStatement(query)) {

            ps.setInt(1, nroLote);
            ps.setInt(2, idUsuario);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapearVacunacion(rs));
                }
            }
        }
        return lista;
    }

    /**
     * {@inheritDoc}
     * <p>
     * Filtra los registros donde {@code proxima_fecha} no es nula y es menor o
     * igual a {@code fechaLimite}, ordenados de forma ascendente para priorizar
     * los refuerzos vencidos o más próximos.
     * </p>
     */
    @Override
    public List<Vacunacion> listarProximasVacunaciones(int idUsuario, LocalDate fechaLimite) throws SQLException {
        List<Vacunacion> lista = new LinkedList<>();
        String query = "SELECT " + COLUMNAS + " FROM gallinero.vacunacion "
                + "WHERE proxima_fecha IS NOT NULL AND proxima_fecha <= ? AND id_usuario = ? "
                + "ORDER BY proxima_fecha ASC";

        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement ps = connection.prepareStatement(query)) {

            ps.setDate(1, Date.valueOf(fechaLimite));
            ps.setInt(2, idUsuario);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapearVacunacion(rs));
                }
            }
        }
        return lista;
    }

    /**
     * Convierte la fila actual del {@link ResultSet} en una entidad {@link Vacunacion}.
     *
     * @param rs Resultado posicionado en la fila a mapear.
     * @return Instancia de {@link Vacunacion} con los valores de la fila.
     * @throws SQLException Si ocurre un error al leer alguna columna.
     */
    private Vacunacion mapearVacunacion(ResultSet rs) throws SQLException {
        int idVacunacion = rs.getInt("id_vacunacion");
        int nroLote = rs.getInt("nro_lote");

        Date sqlFechaVacunacion = rs.getDate("fecha_vacunacion");
        LocalDate fechaVacunacion = (sqlFechaVacunacion != null) ? sqlFechaVacunacion.toLocalDate() : null;

        String tipoVacuna = rs.getString("tipo_vacuna");
        String dosisOVia = rs.getString("dosis_o_via");

        Date sqlProximaFecha = rs.getDate("proxima_fecha");
        LocalDate proximaFecha = (sqlProximaFecha != null) ? sqlProximaFecha.toLocalDate() : null;

        String observaciones = rs.getString("observaciones");

        BigDecimal monto = rs.getBigDecimal("monto");
        if (monto == null) {
            monto = BigDecimal.ZERO;
        }

        return new Vacunacion(idVacunacion, nroLote, fechaVacunacion, tipoVacuna, dosisOVia, proximaFecha, observaciones, monto);
    }

    /**
     * {@inheritDoc}
     * El orden descendente por fecha_vacunacion deja primero las más recientes.
     */
    @Override
    public List<Vacunacion> listarTodas(int idUsuario) throws SQLException {
        String query = "SELECT " + COLUMNAS + " FROM gallinero.vacunacion WHERE id_usuario = ? ORDER BY fecha_vacunacion DESC, nro_lote ASC";
        List<Vacunacion> list = new LinkedList<>();

        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement ps = connection.prepareStatement(query)) {

            ps.setInt(1, idUsuario);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapearVacunacion(rs));
                }
            }
        }
        return list;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public List<Vacunacion> listarPorRangoFechas(int idUsuario, LocalDate fechaDesde, LocalDate fechaHasta) throws SQLException {
        String query = "SELECT " + COLUMNAS + " FROM gallinero.vacunacion "
                + "WHERE id_usuario = ? AND fecha_vacunacion BETWEEN ? AND ? "
                + "ORDER BY fecha_vacunacion ASC, id_vacunacion ASC";
        List<Vacunacion> list = new LinkedList<>();

        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement ps = connection.prepareStatement(query)) {

            ps.setInt(1, idUsuario);
            ps.setDate(2, Date.valueOf(fechaDesde));
            ps.setDate(3, Date.valueOf(fechaHasta));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapearVacunacion(rs));
                }
            }
        }
        return list;
    }
}