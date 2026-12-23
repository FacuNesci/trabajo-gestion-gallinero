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
import com.gallinero.model.CompraAlimento;

public class CompraAlimentoDAOjdbc implements CompraAlimentoDAO{

    private static final String COLUMNAS = "id_compra, fecha_compra, tipo_alimento, cantidad_bolsas, precio_por_bolsa, proveedor";    

    @Override
    public void insertarCompra(int idUsuario, CompraAlimento compra) throws SQLException {
        String insert = "INSERT INTO gallinero.compra_alimento(id_usuario, fecha_compra, tipo_alimento, cantidad_bolsas, precio_por_bolsa, proveedor) VALUES (?,?,?,?,?,?)";

        try (Connection conexion = DatabaseConfig.getConnection()) {
            conexion.setAutoCommit(false);
            try (PreparedStatement ps = conexion.prepareStatement(insert, Statement.RETURN_GENERATED_KEYS)) {
                ps.setInt(1, idUsuario);
                ps.setDate(2, Date.valueOf(compra.getFechaCompra()));
                ps.setString(3, compra.getTipoAlimento());
                ps.setInt(4, compra.getCantidadBolsas());
                ps.setBigDecimal(5, compra.getPrecioPorBolsa());
                ps.setString(6, compra.getProveedor());

                ps.executeUpdate();

                try (ResultSet generatedKeys = ps.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        compra.setIdCompra(generatedKeys.getInt(1));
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
     * Actualiza una compra de alimento existente dentro de una transacción explícita.
     *
     * @param idUsuario Identificador del usuario propietario de la compra.
     * @param compra Entidad {@link CompraAlimento} con los valores finales a persistir.
     * @throws SQLException Si ocurre un error al actualizar la base de datos.
     */
    @Override
    public void actualizar(int idUsuario, CompraAlimento compra) throws SQLException {
        String update = "UPDATE gallinero.compra_alimento SET fecha_compra = ?, tipo_alimento = ?, "
                + "cantidad_bolsas = ?, precio_por_bolsa = ?, proveedor = ? WHERE id_compra = ? AND id_usuario = ?";

        try (Connection conexion = DatabaseConfig.getConnection()) {
            conexion.setAutoCommit(false);
            try (PreparedStatement ps = conexion.prepareStatement(update)) {
                ps.setDate(1, Date.valueOf(compra.getFechaCompra()));
                ps.setString(2, compra.getTipoAlimento());
                ps.setInt(3, compra.getCantidadBolsas());
                ps.setBigDecimal(4, compra.getPrecioPorBolsa());
                ps.setString(5, compra.getProveedor());
                ps.setInt(6, compra.getIdCompra());
                ps.setInt(7, idUsuario);

                int filasAfectadas = ps.executeUpdate();
                if (filasAfectadas == 0) {
                    conexion.rollback();
                    throw new SQLException("No existe una compra registrada con el ID: " + compra.getIdCompra());
                }
                conexion.commit();
            } catch (SQLException e) {
                conexion.rollback();
                throw e;
            }
        }
    }

    @Override
    public Optional<CompraAlimento> buscarPorId(int idUsuario, int idCompra) throws SQLException {
        String query = "SELECT " + COLUMNAS + " FROM compra_alimento WHERE id_compra = ? AND id_usuario = ?";

        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement ps = connection.prepareStatement(query)) {

            ps.setInt(1, idCompra);
            ps.setInt(2, idUsuario);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapearCompraAlimento(rs));
                }
            }
        }
        return Optional.empty();
    }
    

    @Override
    public List<CompraAlimento> listarTodas(int idUsuario) throws SQLException {
        String query = "SELECT " + COLUMNAS + " FROM gallinero.compra_alimento WHERE id_usuario = ? ORDER BY fecha_compra DESC, id_compra DESC";
        List<CompraAlimento> lista = new LinkedList<>();

        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement ps = connection.prepareStatement(query)) {

            ps.setInt(1, idUsuario);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapearCompraAlimento(rs));
                }
            }
        }
        return lista;
    }
    

    @Override
    public List<CompraAlimento> listarPorRangoFechas(int idUsuario, LocalDate fechaDesde, LocalDate fechaHasta) throws SQLException {
        String query = "SELECT " + COLUMNAS + " FROM gallinero.compra_alimento WHERE fecha_compra BETWEEN ? AND ? AND id_usuario = ? ORDER BY fecha_compra ASC, id_compra ASC";
        List<CompraAlimento> lista = new LinkedList<>();

        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement ps = connection.prepareStatement(query)) {

            ps.setDate(1, Date.valueOf(fechaDesde));
            ps.setDate(2, Date.valueOf(fechaHasta));
            ps.setInt(3, idUsuario);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapearCompraAlimento(rs));
                }
            }
        }
        return lista;
    }

    /**
     * Convierte la fila actual del {@link ResultSet} en una entidad {@link CompraAlimento}.
     *
     * @param rs Resultado posicionado en la fila a mapear.
     * @return Instancia de {@link CompraAlimento} con los valores de la fila.
     * @throws SQLException Si ocurre un error al leer alguna columna.
     */
    private CompraAlimento mapearCompraAlimento(ResultSet rs) throws SQLException {
        int idCompra = rs.getInt("id_compra");
        Date sqlDate = rs.getDate("fecha_compra");
        LocalDate fechaCompra = (sqlDate != null) ? sqlDate.toLocalDate() : null;
        String tipoAlimento = rs.getString("tipo_alimento");
        int cantidadBolsas = rs.getInt("cantidad_bolsas");
        BigDecimal precioPorBolsa = rs.getBigDecimal("precio_por_bolsa");
        String proveedor = rs.getString("proveedor");

        return new CompraAlimento(idCompra, fechaCompra, tipoAlimento, cantidadBolsas, precioPorBolsa, proveedor);
    }
    
}
