package com.gallinero.repository;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;
import java.util.Optional;

import com.gallinero.config.DatabaseConfig;
import com.gallinero.model.GastoGeneral;

/**
 * Implementación JDBC de {@link GastoGeneralDAO} sobre PostgreSQL.
 * <p>
 * Obtiene las conexiones mediante {@link DatabaseConfig} y administra transacciones
 * explícitas en la inserción. La clave primaria {@code id_gasto} es autogenerada
 * por la base de datos y se recupera tras ejecutar el {@code INSERT}. Las consultas
 * de lectura utilizan try-with-resources para liberar los recursos JDBC.
 * </p>
 *
 * @see GastoGeneralDAO
 * @see DatabaseConfig
 */
public class GastoGeneralDAOjdbc implements GastoGeneralDAO {

    private static final String COLUMNAS = "id_gasto, fecha_gasto, descripcion_gasto, monto";

    /**
     * {@inheritDoc}
     * <p>
     * La inserción se ejecuta dentro de una transacción explícita y asigna al objeto
     * {@link GastoGeneral} el identificador autogenerado por PostgreSQL.
     * </p>
     */
    @Override
    public void insertarGasto(int idUsuario, GastoGeneral gasto) throws SQLException {
        String insert = "INSERT INTO gasto_general (id_usuario, fecha_gasto, descripcion_gasto, monto) VALUES (?, ?, ?, ?)";

        try (Connection conexion = DatabaseConfig.getConnection()) {
            conexion.setAutoCommit(false);
            try (PreparedStatement ps = conexion.prepareStatement(insert, Statement.RETURN_GENERATED_KEYS)) {
                ps.setInt(1, idUsuario);
                ps.setDate(2, Date.valueOf(gasto.getFechaGasto()));
                ps.setString(3, gasto.getDescripcion());
                ps.setBigDecimal(4, gasto.getMonto());

                ps.executeUpdate();

                try (ResultSet generatedKeys = ps.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        gasto.setIdGasto(generatedKeys.getInt(1));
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
     * Actualiza un gasto general existente dentro de una transacción explícita.
     *
     * @param idUsuario Identificador del usuario propietario del gasto.
     * @param gasto Entidad {@link GastoGeneral} con los valores finales a persistir.
     * @throws SQLException Si ocurre un error al actualizar la base de datos.
     */
    @Override
    public void actualizar(int idUsuario, GastoGeneral gasto) throws SQLException {
        String update = "UPDATE gasto_general SET fecha_gasto = ?, descripcion_gasto = ?, monto = ? WHERE id_gasto = ? AND id_usuario = ?";

        try (Connection conexion = DatabaseConfig.getConnection()) {
            conexion.setAutoCommit(false);
            try (PreparedStatement ps = conexion.prepareStatement(update)) {
                ps.setDate(1, Date.valueOf(gasto.getFechaGasto()));
                ps.setString(2, gasto.getDescripcion());
                ps.setBigDecimal(3, gasto.getMonto());
                ps.setInt(4, gasto.getIdGasto());
                ps.setInt(5, idUsuario);

                int filasAfectadas = ps.executeUpdate();
                if (filasAfectadas == 0) {
                    conexion.rollback();
                    throw new SQLException("No existe un gasto registrado con el ID: " + gasto.getIdGasto());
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
     * Devuelve {@link Optional#empty()} cuando no existe un gasto con el identificador indicado.
     * </p>
     */
    @Override
    public Optional<GastoGeneral> buscarPorId(int idUsuario, int idGasto) throws SQLException {
        String query = "SELECT " + COLUMNAS + " FROM gasto_general WHERE id_gasto = ? AND id_usuario = ?";

        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement ps = connection.prepareStatement(query)) {
            ps.setInt(1, idGasto);
            ps.setInt(2, idUsuario);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapearGastoGeneral(rs));
                }
            }
        }
        return Optional.empty();
    }

    /**
     * {@inheritDoc}
     * <p>
     * Ordena los resultados de forma descendente por {@code fecha_gasto} e {@code id_gasto}.
     * </p>
     */
    @Override
    public List<GastoGeneral> listarTodos(int idUsuario) throws SQLException {
        String query = "SELECT " + COLUMNAS + " FROM gasto_general WHERE id_usuario = ? ORDER BY fecha_gasto DESC, id_gasto DESC";
        List<GastoGeneral> list = new LinkedList<>();

        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement ps = connection.prepareStatement(query)) {
            ps.setInt(1, idUsuario);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapearGastoGeneral(rs));
                }
            }
        }
        return list;
    }

    /**
     * {@inheritDoc}
     * <p>
     * El rango es inclusivo en ambos extremos y se ordena de forma ascendente por {@code fecha_gasto}.
     * </p>
     */
    @Override
    public List<GastoGeneral> listarPorRangoFechas(int idUsuario, LocalDate desde, LocalDate hasta) throws SQLException {
        String query = "SELECT " + COLUMNAS + " FROM gasto_general WHERE fecha_gasto BETWEEN ? AND ? AND id_usuario = ? ORDER BY fecha_gasto ASC, id_gasto ASC";
        List<GastoGeneral> lista = new LinkedList<>();

        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement ps = connection.prepareStatement(query)) {
            ps.setDate(1, Date.valueOf(desde));
            ps.setDate(2, Date.valueOf(hasta));
            ps.setInt(3, idUsuario);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapearGastoGeneral(rs));
                }
            }
        }
        return lista;
    }

    /**
     * Convierte la fila actual del {@link ResultSet} en una entidad {@link GastoGeneral}.
     *
     * @param rs Resultado posicionado en la fila a mapear.
     * @return Instancia de {@link GastoGeneral} con los valores de la fila.
     * @throws SQLException Si ocurre un error al leer alguna columna.
     */
    private GastoGeneral mapearGastoGeneral(ResultSet rs) throws SQLException {
        int idGasto = rs.getInt("id_gasto");
        Date sqlDate = rs.getDate("fecha_gasto");
        LocalDate fechaGasto = (sqlDate != null) ? sqlDate.toLocalDate() : null;
        String descripcion = rs.getString("descripcion_gasto");
        BigDecimal monto = rs.getBigDecimal("monto");

        return new GastoGeneral(idGasto, fechaGasto, descripcion, monto);
    }
}