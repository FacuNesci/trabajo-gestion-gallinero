package com.gallinero.repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.sql.Date;
import java.util.List;
import java.util.Optional;

import com.gallinero.config.DatabaseConfig;
import com.gallinero.model.Lote;

/**
 * Implementación JDBC de {@link LoteDAO} sobre PostgreSQL.
 * <p>
 * Obtiene las conexiones mediante {@link DatabaseConfig} y administra
 * transacciones explícitas en las operaciones de escritura, revirtiendo los
 * cambios ante cualquier error. Las consultas de lectura utilizan try-with-resources
 * para cerrar automáticamente los recursos JDBC.
 * </p>
 *
 * @see LoteDAO
 * @see DatabaseConfig
 */
public class LoteDAOjdbc implements LoteDAO{

    private static final String COLUMNAS = "nro_lote, fecha_nacimiento, cantidad_gallinas_inicial, cant_gallinas_actual, raza";

    /**
     * {@inheritDoc}
     * <p>
     * La inserción se ejecuta dentro de una transacción que se confirma solo si
     * la sentencia finaliza correctamente.
     * </p>
     */
    @Override
    public void insertarLote(int idUsuario, Lote lote) throws SQLException {
        String insert = "INSERT INTO lote (id_usuario, nro_lote, fecha_nacimiento, cantidad_gallinas_inicial, cant_gallinas_actual, raza) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conexion = DatabaseConfig.getConnection()) {
            conexion.setAutoCommit(false);
            try (PreparedStatement ps = conexion.prepareStatement(insert)) {
                ps.setInt(1, idUsuario);
                ps.setInt(2, lote.getNroLote());
                ps.setDate(3, java.sql.Date.valueOf(lote.getFechaNacimiento()));
                ps.setInt(4, lote.getCantidadGallinasInicial());
                ps.setInt(5, lote.getCantGallinasActual());
                ps.setString(6, lote.getRaza());

                ps.executeUpdate();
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
     * Recorre el {@link ResultSet} completo y mapea cada fila a una instancia de
     * {@link Lote}.
     * </p>
     */
    @Override
    public List<Lote> listarLotes(int idUsuario) throws SQLException {
        List<Lote> lista = new ArrayList<>();

        String query = "SELECT " + COLUMNAS + " FROM lote WHERE id_usuario = ? ORDER BY nro_lote";

        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement ps = connection.prepareStatement(query)) {

            ps.setInt(1, idUsuario);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapearLote(rs));
                }
            }
        }

        return lista;
    }


    /**
     * {@inheritDoc}
     * <p>
     * Si ninguna fila coincide con el número de lote, se revierte la transacción
     * y se lanza una {@link SQLException} para que el llamador distinga el caso de
     * un lote inexistente.
     * </p>
     */
    @Override
    public void actualizarCantidades(int idUsuario, int nroLote, int nuevaCantidad) throws SQLException {
        String update = "UPDATE lote SET cant_gallinas_actual = ? WHERE nro_lote = ? AND id_usuario = ?";

        try (Connection connection = DatabaseConfig.getConnection()) {
            connection.setAutoCommit(false);
            try (PreparedStatement ps = connection.prepareStatement(update)) {
                ps.setInt(1, nuevaCantidad);
                ps.setInt(2, nroLote);
                ps.setInt(3, idUsuario);

                int filasAfectadas = ps.executeUpdate();
                if (filasAfectadas == 0) {
                    connection.rollback();
                    throw new SQLException("No se encontró el lote número " + nroLote + " para actualizar.");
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
     * Actualiza fecha de nacimiento, cantidades y raza del lote dentro de una
     * transacción. Si no existe el número de lote, revierte la transacción y
     * lanza una {@link IllegalArgumentException}.
     * </p>
     */
    @Override
    public void actualizarLote(int idUsuario, Lote lote) throws SQLException {
        String update = "UPDATE lote SET fecha_nacimiento = ?, cantidad_gallinas_inicial = ?, cant_gallinas_actual = ?, raza = ? WHERE nro_lote = ? AND id_usuario = ?";

        try (Connection connection = DatabaseConfig.getConnection()) {
            connection.setAutoCommit(false);
            try (PreparedStatement ps = connection.prepareStatement(update)) {
                ps.setDate(1, java.sql.Date.valueOf(lote.getFechaNacimiento()));
                ps.setInt(2, lote.getCantidadGallinasInicial());
                ps.setInt(3, lote.getCantGallinasActual());
                ps.setString(4, lote.getRaza());
                ps.setInt(5, lote.getNroLote());
                ps.setInt(6, idUsuario);

                int filasAfectadas = ps.executeUpdate();
                if (filasAfectadas == 0) {
                    connection.rollback();
                    throw new IllegalArgumentException("No existe el lote número " + lote.getNroLote());
                }
                connection.commit();
            } catch (SQLException e) {
                connection.rollback();
                throw e;
            }
        }
    }

    /**
     * Actualiza un lote existente delegando en la sentencia de actualización completa.
     *
     * @param idUsuario Identificador del usuario propietario del lote.
     * @param lote Entidad {@link Lote} con los valores finales a persistir.
     * @throws SQLException Si ocurre un error al actualizar la base de datos.
     */
    @Override
    public void actualizar(int idUsuario, Lote lote) throws SQLException {
        actualizarLote(idUsuario, lote);
    }

    /**
     * {@inheritDoc}
     * <p>
     * Devuelve {@link Optional#empty()} cuando la consulta no encuentra filas.
     * </p>
     */
    @Override
    public Optional<Lote> buscarPorNumero(int idUsuario, int nroLote) throws SQLException {
        String query = "SELECT " + COLUMNAS + " FROM lote WHERE nro_lote = ? AND id_usuario = ?";

        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement ps = connection.prepareStatement(query)) {

            ps.setInt(1, nroLote);
            ps.setInt(2, idUsuario);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapearLote(rs));
                }
            }
        }
        return Optional.empty();
    }

    /**
     * Convierte la fila actual del {@link ResultSet} en una entidad {@link Lote}.
     *
     * @param rs Resultado posicionado en la fila a mapear.
     * @return Instancia de {@link Lote} con los valores de la fila.
     * @throws SQLException Si ocurre un error al leer alguna columna.
     */
    private Lote mapearLote(ResultSet rs) throws SQLException {
        int nroLote = rs.getInt("nro_lote");
        Date sqlDate = rs.getDate("fecha_nacimiento");
        LocalDate fechaNacimiento = (sqlDate != null) ? sqlDate.toLocalDate() : null;
        int cantidadGallinasInicial = rs.getInt("cantidad_gallinas_inicial");
        int cantGallinasActual = rs.getInt("cant_gallinas_actual");
        String raza = rs.getString("raza");

        return new Lote(nroLote, fechaNacimiento, cantidadGallinasInicial, cantGallinasActual, raza);
    }
    
}
