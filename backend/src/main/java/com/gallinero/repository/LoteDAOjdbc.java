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

public class LoteDAOjdbc implements LoteDAO{

    @Override
    public void insertarLote(Lote lote) throws SQLException {
        String insert = "INSERT INTO lote (nro_lote, fecha_nacimiento, cantidad_gallinas_inicial, cant_gallinas_actual) VALUES (?, ?, ?, ?)";
        try (Connection conexion = DatabaseConfig.getConnection()) {
            conexion.setAutoCommit(false);
            try (PreparedStatement ps = conexion.prepareStatement(insert)) {
                ps.setInt(1, lote.getNroLote());
                ps.setDate(2, java.sql.Date.valueOf(lote.getFechaNacimiento()));
                ps.setInt(3, lote.getCantidadGallinasInicial());
                ps.setInt(4, lote.getCantGallinasActual());

                ps.executeUpdate();
                conexion.commit();
            } catch (SQLException e) {
                conexion.rollback();
                throw e;
            }
        }
    
    }

    @Override
    public List<Lote> listarLotes() throws SQLException {
        List<Lote> lista = new ArrayList<>();

        String query = "SELECT nro_lote, fecha_nacimiento, cantidad_gallinas_inicial, cant_gallinas_actual "
                + "FROM lote ORDER BY nro_lote";

        try (Connection connection = DatabaseConfig.getConnection(); PreparedStatement ps = connection.prepareStatement(query); ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                int nroLote = rs.getInt("nro_lote");
                java.sql.Date sqlDate = rs.getDate("fecha_nacimiento");
                LocalDate fechaNacimiento = (sqlDate != null) ? sqlDate.toLocalDate() : null;
                int cantidadGallinasInicial = rs.getInt("cantidad_gallinas_inicial");
                int cantGallinasActual = rs.getInt("cant_gallinas_actual");

                Lote lote = new Lote(nroLote, fechaNacimiento, cantidadGallinasInicial, cantGallinasActual);
                lista.add(lote);
            }
        }

        return lista;
    }


    @Override
    public void actualizarCantidades(int nroLote, int nuevaCantidad) throws SQLException {
        String update = "UPDATE lote SET cant_gallinas_actual = ? WHERE nro_lote = ?";

        try (Connection connection = DatabaseConfig.getConnection()) {
            connection.setAutoCommit(false);
            try (PreparedStatement ps = connection.prepareStatement(update)) {
                ps.setInt(1, nuevaCantidad);
                ps.setInt(2, nroLote);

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

    @Override
    public Optional<Lote> buscarPorNumero(int nroLote) throws SQLException {
        String query = "SELECT nro_lote, fecha_nacimiento, cantidad_gallinas_inicial, cant_gallinas_actual "
                + "FROM lote WHERE nro_lote = ?";

        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement ps = connection.prepareStatement(query)) {

            ps.setInt(1, nroLote);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapearLote(rs));
                }
            }
        }
        return Optional.empty();
    }

    private Lote mapearLote(ResultSet rs) throws SQLException {
        int nroLote = rs.getInt("nro_lote");
        Date sqlDate = rs.getDate("fecha_nacimiento");
        LocalDate fechaNacimiento = (sqlDate != null) ? sqlDate.toLocalDate() : null;
        int cantidadGallinasInicial = rs.getInt("cantidad_gallinas_inicial");
        int cantGallinasActual = rs.getInt("cant_gallinas_actual");

        return new Lote(nroLote, fechaNacimiento, cantidadGallinasInicial, cantGallinasActual);
    }
    
}
