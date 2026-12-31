package com.gallinero.repository;

import com.gallinero.config.DatabaseConfig;
import com.gallinero.model.Pedido;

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
 * Implementación JDBC de {@link PedidoDAO} sobre PostgreSQL.
 * <p>
 * Obtiene las conexiones mediante {@link DatabaseConfig} y administra transacciones
 * explícitas en las operaciones de escritura ({@code INSERT} y {@code UPDATE}).
 * La clave primaria {@code id_pedido} es autogenerada por la base de datos y se recupera
 * tras insertar. Las consultas de lectura utilizan try-with-resources para liberar los
 * recursos JDBC.
 * </p>
 *
 * @see PedidoDAO
 * @see DatabaseConfig
 */
public class PedidoDAOjdbc implements PedidoDAO {

    private static final String COLUMNAS = "id_pedido, fecha_pedido, cantidad_maples, tipo_maple_pedido, precio_por_maple, cliente, estado";

    /**
     * {@inheritDoc}
     * <p>
     * La inserción se ejecuta dentro de una transacción explícita y asigna al objeto
     * {@link Pedido} el identificador autogenerado por PostgreSQL.
     * </p>
     */
    @Override
    public void insertarPedido(int idUsuario, Pedido pedido) throws SQLException {
        String insert = "INSERT INTO gallinero.pedido (id_usuario, fecha_pedido, cantidad_maples, tipo_maple_pedido, precio_por_maple, cliente, estado) VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection connection = DatabaseConfig.getConnection()) {
            connection.setAutoCommit(false);
            try (PreparedStatement ps = connection.prepareStatement(insert, Statement.RETURN_GENERATED_KEYS)) {
                ps.setInt(1, idUsuario);
                ps.setDate(2, Date.valueOf(pedido.getFechaPedido()));
                ps.setBigDecimal(3, pedido.getCantidadMaples());
                ps.setString(4, pedido.getTipoMaplePedido());
                ps.setBigDecimal(5, pedido.getPrecioPorMaple());
                ps.setString(6, pedido.getCliente());
                ps.setString(7, pedido.getEstado());

                ps.executeUpdate();

                try (ResultSet generatedKeys = ps.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        pedido.setIdPedido(generatedKeys.getInt(1));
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
     * Actualiza un pedido existente dentro de una transacción explícita.
     *
     * @param idUsuario Identificador del usuario propietario del pedido.
     * @param pedido Entidad {@link Pedido} con los valores finales a persistir.
     * @throws SQLException Si ocurre un error al actualizar la base de datos.
     */
    @Override
    public void actualizar(int idUsuario, Pedido pedido) throws SQLException {
        String update = "UPDATE gallinero.pedido SET fecha_pedido = ?, cantidad_maples = ?, tipo_maple_pedido = ?, "
                + "precio_por_maple = ?, cliente = ?, estado = ? WHERE id_pedido = ? AND id_usuario = ?";

        try (Connection connection = DatabaseConfig.getConnection()) {
            connection.setAutoCommit(false);
            try (PreparedStatement ps = connection.prepareStatement(update)) {
                ps.setDate(1, Date.valueOf(pedido.getFechaPedido()));
                ps.setBigDecimal(2, pedido.getCantidadMaples());
                ps.setString(3, pedido.getTipoMaplePedido());
                ps.setBigDecimal(4, pedido.getPrecioPorMaple());
                if (pedido.getCliente() != null) {
                    ps.setString(5, pedido.getCliente());
                } else {
                    ps.setNull(5, Types.VARCHAR);
                }
                ps.setString(6, pedido.getEstado());
                ps.setInt(7, pedido.getIdPedido());
                ps.setInt(8, idUsuario);

                int filasAfectadas = ps.executeUpdate();
                if (filasAfectadas == 0) {
                    connection.rollback();
                    throw new SQLException("No existe un pedido registrado con el ID: " + pedido.getIdPedido());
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
     * Devuelve {@link Optional#empty()} cuando no existe un pedido con el identificador indicado.
     * </p>
     */
    @Override
    public Optional<Pedido> buscarPorId(int idUsuario, int idPedido) throws SQLException {
        String query = "SELECT " + COLUMNAS + " FROM gallinero.pedido WHERE id_pedido = ? AND id_usuario = ?";

        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement ps = connection.prepareStatement(query)) {
            ps.setInt(1, idPedido);
            ps.setInt(2, idUsuario);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapearPedido(rs));
                }
            }
        }
        return Optional.empty();
    }

    /**
     * {@inheritDoc}
     * <p>
     * Ordena los resultados de forma descendente por {@code fecha_pedido} e {@code id_pedido}.
     * </p>
     */
    @Override
    public List<Pedido> listarTodos(int idUsuario) throws SQLException {
        List<Pedido> list = new LinkedList<>();
        String query = "SELECT " + COLUMNAS + " FROM gallinero.pedido WHERE id_usuario = ? ORDER BY fecha_pedido DESC, id_pedido DESC";

        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement ps = connection.prepareStatement(query)) {
            ps.setInt(1, idUsuario);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapearPedido(rs));
                }
            }
        }
        return list;
    }

    /**
     * {@inheritDoc}
     * <p>
     * Ordena los pedidos pendientes de forma ascendente por {@code fecha_pedido} para priorizar
     * las entregas más próximas.
     * </p>
     */
    @Override
    public List<Pedido> listarPorEstado(int idUsuario, String estado) throws SQLException {
        List<Pedido> list = new LinkedList<>();
        String query = "SELECT " + COLUMNAS + " FROM gallinero.pedido WHERE estado = ? AND id_usuario = ? ORDER BY fecha_pedido ASC, id_pedido ASC";

        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement ps = connection.prepareStatement(query)) {
            ps.setString(1, estado);
            ps.setInt(2, idUsuario);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapearPedido(rs));
                }
            }
        }
        return list;
    }

    /**
     * {@inheritDoc}
     * <p>
     * El rango es inclusivo en ambos extremos y se ordena de forma ascendente por {@code fecha_pedido}.
     * </p>
     */
    @Override
    public List<Pedido> listarPorRangoFechas(int idUsuario, LocalDate fechaDesde, LocalDate fechaHasta) throws SQLException {
        List<Pedido> list = new LinkedList<>();
        String query = "SELECT " + COLUMNAS + " FROM gallinero.pedido WHERE fecha_pedido BETWEEN ? AND ? AND id_usuario = ? ORDER BY fecha_pedido ASC, id_pedido ASC";

        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement ps = connection.prepareStatement(query)) {
            ps.setDate(1, Date.valueOf(fechaDesde));
            ps.setDate(2, Date.valueOf(fechaHasta));
            ps.setInt(3, idUsuario);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapearPedido(rs));
                }
            }
        }
        return list;
    }

    /**
     * {@inheritDoc}
     * <p>
     * Ejecuta la actualización dentro de una transacción explícita.
     * </p>
     */
    @Override
    public boolean actualizarEstado(int idUsuario, int idPedido, String estado) throws SQLException {
        String update = "UPDATE gallinero.pedido SET estado = ? WHERE id_pedido = ? AND id_usuario = ?";

        try (Connection connection = DatabaseConfig.getConnection()) {
            connection.setAutoCommit(false);
            try (PreparedStatement ps = connection.prepareStatement(update)) {
                ps.setString(1, estado);
                ps.setInt(2, idPedido);
                ps.setInt(3, idUsuario);
                int filasAfectadas = ps.executeUpdate();
                connection.commit();
                return filasAfectadas > 0;
            } catch (SQLException e) {
                connection.rollback();
                throw e;
            }
        }
    }

    /**
     * Convierte la fila actual del {@link ResultSet} en una entidad {@link Pedido}.
     *
     * @param rs Resultado posicionado en la fila a mapear.
     * @return Instancia de {@link Pedido} con los valores de la fila.
     * @throws SQLException Si ocurre un error al leer alguna columna.
     */
    private Pedido mapearPedido(ResultSet rs) throws SQLException {
        int idPedido = rs.getInt("id_pedido");
        Date sqlDate = rs.getDate("fecha_pedido");
        LocalDate fechaPedido = (sqlDate != null) ? sqlDate.toLocalDate() : null;
        BigDecimal cantidadMaples = rs.getBigDecimal("cantidad_maples");
        String tipoMaplePedido = rs.getString("tipo_maple_pedido");
        BigDecimal precioPorMaple = rs.getBigDecimal("precio_por_maple");
        String cliente = rs.getString("cliente");
        String estado = rs.getString("estado");

        return new Pedido(idPedido, fechaPedido, cantidadMaples, tipoMaplePedido, precioPorMaple, cliente, estado);
    }
}