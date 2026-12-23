package com.gallinero.service;

import com.gallinero.model.Usuario;
import com.gallinero.repository.UsuarioDAO;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public class UsuarioDAOStub implements UsuarioDAO {

    private final Map<String, Usuario> usuariosPorEmail = new HashMap<String, Usuario>();
    private int secuenciaId = 1;

    @Override
    public Optional<Usuario> buscarPorEmail(String email) throws SQLException {
        Usuario usuario = usuariosPorEmail.get(email);
        if (usuario == null) {
            return Optional.empty();
        }
        return Optional.of(copiar(usuario));
    }

    @Override
    public Usuario insertarUsuario(Usuario usuario) throws SQLException {
        if (usuario == null) {
            throw new IllegalArgumentException("El usuario no puede ser nulo");
        }
        if (usuariosPorEmail.containsKey(usuario.getEmail())) {
            throw new SQLException("Ya existe un usuario con ese email", "23505");
        }

        Usuario guardado = new Usuario(
                secuenciaId++,
                usuario.getEmail(),
                usuario.getNombre(),
                usuario.getPasswordHash(),
                LocalDateTime.now()
        );
        usuariosPorEmail.put(guardado.getEmail(), copiar(guardado));
        return copiar(guardado);
    }

    private Usuario copiar(Usuario usuario) {
        return new Usuario(
                usuario.getIdUsuario(),
                usuario.getEmail(),
                usuario.getNombre(),
                usuario.getPasswordHash(),
                usuario.getFechaCreacion()
        );
    }
}
