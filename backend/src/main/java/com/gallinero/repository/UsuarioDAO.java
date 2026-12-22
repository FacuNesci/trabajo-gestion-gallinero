package com.gallinero.repository;

import java.sql.SQLException;
import java.util.Optional;

import com.gallinero.model.Usuario;

/**
 * Define el contrato de persistencia para la entidad Usuario.
 */
public interface UsuarioDAO {

    /**
     * Busca un usuario por su correo electrónico.
     *
     * @param email Correo electrónico a buscar.
     * @return Un Optional con el usuario encontrado, o vacío si no existe.
     * @throws SQLException Si ocurre un error al consultar la base de datos.
     */
    Optional<Usuario> buscarPorEmail(String email) throws SQLException;

    /**
     * Inserta un nuevo usuario y asigna el identificador autogenerado.
     *
     * @param usuario Entidad Usuario con email, nombre y passwordHash.
     * @return El usuario persistido con su idUsuario asignado.
     * @throws SQLException Si ocurre un error de integridad o acceso a la base de datos.
     */
    Usuario insertarUsuario(Usuario usuario) throws SQLException;
}
