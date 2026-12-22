package com.gallinero.repository;

import com.gallinero.config.DatabaseConfig;
import com.gallinero.model.Usuario;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.Optional;

/**
 * Implementación JDBC de UsuarioDAO sobre PostgreSQL.
 * Obtiene las conexiones mediante DatabaseConfig y administra transacciones
 * explícitas en la inserción. Las consultas utilizan try-with-resources.
 */
public class UsuarioDAOjdbc implements UsuarioDAO {

    private static final String COLUMNAS = "id_usuario, email, nombre, password_hash, fecha_creacion";

    /**
     * {@inheritDoc}
     */
    @Override
    public Optional<Usuario> buscarPorEmail(String email) throws SQLException {
        String select = "SELECT " + COLUMNAS + " FROM gallinero.usuario WHERE email = ?";

        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement ps = connection.prepareStatement(select)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapearUsuario(rs));
                }
            }
        }
        return Optional.empty();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Usuario insertarUsuario(Usuario usuario) throws SQLException {
        String insert = "INSERT INTO gallinero.usuario (email, nombre, password_hash) VALUES (?, ?, ?)";

        try (Connection connection = DatabaseConfig.getConnection()) {
            connection.setAutoCommit(false);
            try (PreparedStatement ps = connection.prepareStatement(insert, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, usuario.getEmail());
                ps.setString(2, usuario.getNombre());
                ps.setString(3, usuario.getPasswordHash());

                ps.executeUpdate();

                try (ResultSet generatedKeys = ps.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        usuario.setIdUsuario(generatedKeys.getInt(1));
                    }
                }

                connection.commit();
            } catch (SQLException e) {
                connection.rollback();
                throw e;
            }
        }
        return usuario;
    }

    private Usuario mapearUsuario(ResultSet rs) throws SQLException {
        Timestamp timestamp = rs.getTimestamp("fecha_creacion");
        LocalDateTime fechaCreacion = null;
        if (timestamp != null) {
            fechaCreacion = timestamp.toLocalDateTime();
        }
        return new Usuario(
                rs.getInt("id_usuario"),
                rs.getString("email"),
                rs.getString("nombre"),
                rs.getString("password_hash"),
                fechaCreacion
        );
    }
}
