package com.gallinero.repository;

import com.gallinero.config.DatabaseConfig;
import com.gallinero.model.BajaGallina;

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

/**
 * Implementación JDBC de {@link BajaGallinaDAO} sobre PostgreSQL.
 * <p>
 * Obtiene las conexiones mediante {@link DatabaseConfig} y administra
 * transacciones explícitas en la inserción. La clave primaria {@code id_baja}
 * es autogenerada por la base de datos y se recupera tras ejecutar el
 * {@code INSERT}. La inserción de un registro dispara automáticamente el trigger
 * {@code trg_baja_gallina}, que descuenta las aves dadas de baja de la población
 * activa del lote en {@code gallinero.lote}. Las consultas de lectura utilizan
 * try-with-resources para liberar los recursos JDBC.
 * </p>
 *
 * @see BajaGallinaDAO
 * @see DatabaseConfig
 */
public class BajaGallinaDAOjdbc implements BajaGallinaDAO {

    private static final String COLUMNAS = "id_baja, nro_lote, fecha_baja, cantidad_bajas, motivo";

    /**
     * {@inheritDoc}
     * <p>
     * La inserción se ejecuta dentro de una transacción que se confirma solo si
     * la sentencia y el trigger asociado finalizan correctamente. Tras insertar,
     * asigna el identificador autogenerado al objeto {@link BajaGallina} recibido.
     * </p>
     */
    @Override
    public void insertarBaja(int idUsuario, BajaGallina baja) throws SQLException {
        String insert = "INSERT INTO gallinero.baja_gallina " + "(id_usuario, nro_lote, fecha_baja, cantidad_bajas, motivo) " + "VALUES (?, ?, ?, ?, ?)";

        try (Connection connection = DatabaseConfig.getConnection()) {
            connection.setAutoCommit(false);
            try (PreparedStatement ps = connection.prepareStatement(insert, Statement.RETURN_GENERATED_KEYS)) {

                ps.setInt(1, idUsuario);
                ps.setInt(2, baja.getNroLote());
                ps.setDate(3, Date.valueOf(baja.getFechaBaja()));
                ps.setInt(4, baja.getCantidadBajas());
                ps.setString(5, baja.getMotivo());

                ps.executeUpdate();

                try (ResultSet generatedKeys = ps.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        baja.setIdBaja(generatedKeys.getInt(1));
                    }
                }

                connection.commit();
            } catch (SQLException e) {
                connection.rollback();
                throw e;
            }
        }
    }

    /**
     * Actualiza una baja de gallinas dentro de una transacción explícita.
     *
     * @param idUsuario Identificador del usuario propietario de la baja.
     * @param baja Entidad {@link BajaGallina} con los valores finales a persistir.
     * @throws SQLException Si ocurre un error al actualizar la base de datos.
     */
    @Override
    public void actualizar(int idUsuario, BajaGallina baja) throws SQLException {
        String update = "UPDATE gallinero.baja_gallina SET nro_lote = ?, fecha_baja = ?, cantidad_bajas = ?, "
                + "motivo = ? WHERE id_baja = ? AND id_usuario = ?";

        try (Connection connection = DatabaseConfig.getConnection()) {
            connection.setAutoCommit(false);
            try (PreparedStatement ps = connection.prepareStatement(update)) {
                ps.setInt(1, baja.getNroLote());
                ps.setDate(2, Date.valueOf(baja.getFechaBaja()));
                ps.setInt(3, baja.getCantidadBajas());
                ps.setString(4, baja.getMotivo());
                ps.setInt(5, baja.getIdBaja());
                ps.setInt(6, idUsuario);

                int filasAfectadas = ps.executeUpdate();
                if (filasAfectadas == 0) {
                    connection.rollback();
                    throw new SQLException("No existe una baja registrada con el ID: " + baja.getIdBaja());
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
     * Devuelve {@link Optional#empty()} cuando no existe un registro de baja
     * con el identificador indicado.
     * </p>
     */
    @Override
    public Optional<BajaGallina> buscarPorId(int idUsuario, int idBaja) throws SQLException {
        String query = "SELECT " + COLUMNAS + " FROM gallinero.baja_gallina " + "WHERE id_baja = ? AND id_usuario = ?";

        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement ps = connection.prepareStatement(query)) {

            ps.setInt(1, idBaja);
            ps.setInt(2, idUsuario);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapearBajaGallina(rs));
                }
            }
        }
        return Optional.empty();
    }

    /**
     * {@inheritDoc}
     * <p>
     * El orden descendente por {@code fecha_baja} deja primero las bajas más
     * recientes del lote.
     * </p>
     */
    @Override
    public List<BajaGallina> listarPorLote(int idUsuario, int nroLote) throws SQLException {
        String query = "SELECT " + COLUMNAS + " FROM gallinero.baja_gallina " + "WHERE nro_lote = ? AND id_usuario = ? ORDER BY fecha_baja DESC";
        List<BajaGallina> list = new LinkedList<>();

        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement ps = connection.prepareStatement(query)) {

            ps.setInt(1, nroLote);
            ps.setInt(2, idUsuario);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapearBajaGallina(rs));
                }
            }
        }
        return list;
    }

    /**
     * {@inheritDoc}
     * <p>
     * El rango es inclusivo en ambos extremos y se ordena de forma ascendente
     * por {@code fecha_baja} y número de lote.
     * </p>
     */
    @Override
    public List<BajaGallina> listarPorRangoFechas(int idUsuario, LocalDate fechaDesde, LocalDate fechaHasta) throws SQLException {
        String query = "SELECT " + COLUMNAS + " FROM gallinero.baja_gallina " + "WHERE fecha_baja BETWEEN ? AND ? AND id_usuario = ? " + "ORDER BY fecha_baja ASC, nro_lote ASC";
        List<BajaGallina> list = new LinkedList<>();

        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement ps = connection.prepareStatement(query)) {

            ps.setDate(1, Date.valueOf(fechaDesde));
            ps.setDate(2, Date.valueOf(fechaHasta));
            ps.setInt(3, idUsuario);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapearBajaGallina(rs));
                }
            }
        }
        return list;
    }

    /**
     * Convierte la fila actual del {@link ResultSet} en una entidad {@link BajaGallina}.
     *
     * @param rs Resultado posicionado en la fila a mapear.
     * @return Instancia de {@link BajaGallina} con los valores de la fila.
     * @throws SQLException Si ocurre un error al leer alguna columna.
     */
    private BajaGallina mapearBajaGallina(ResultSet rs) throws SQLException {
        int idBaja = rs.getInt("id_baja");
        int nroLote = rs.getInt("nro_lote");
        Date sqlDate = rs.getDate("fecha_baja");
        LocalDate fechaBaja = (sqlDate != null) ? sqlDate.toLocalDate() : null;
        int cantidadBajas = rs.getInt("cantidad_bajas");
        String motivo = rs.getString("motivo");

        return new BajaGallina(idBaja, nroLote, fechaBaja, cantidadBajas, motivo);
    }

    /**
     * {@inheritDoc}
     * El orden descendente por fecha_baja deja primero las bajas más recientes.
     */
    @Override
    public List<BajaGallina> listarTodas(int idUsuario) throws SQLException {
        String query = "SELECT " + COLUMNAS + " FROM gallinero.baja_gallina WHERE id_usuario = ? ORDER BY fecha_baja DESC, nro_lote ASC";
        List<BajaGallina> list = new LinkedList<>();

        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement ps = connection.prepareStatement(query)) {

            ps.setInt(1, idUsuario);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapearBajaGallina(rs));
                }
            }
        }
        return list;
    }
}