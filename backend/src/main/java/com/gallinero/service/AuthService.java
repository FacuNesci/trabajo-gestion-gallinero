package com.gallinero.service;

import java.sql.SQLException;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;

import com.gallinero.dto.AuthResponseDTO;
import com.gallinero.dto.LoginRequestDTO;
import com.gallinero.dto.RegisterRequestDTO;
import com.gallinero.model.Usuario;
import com.gallinero.repository.UsuarioDAO;
import com.gallinero.util.PasswordUtil;
import com.gallinero.util.SesionManager;

/**
 * Servicio de lógica de negocio para el registro, inicio y cierre de sesión de usuarios.
 */
public class AuthService {

    private static final String CODIGO_DUPLICADO = "23505";

    private final UsuarioDAO usuarioDAO;

    /**
     * Construye el servicio inyectando su dependencia de acceso a datos.
     *
     * @param usuarioDAO Implementación de UsuarioDAO (JDBC o stub de prueba).
     */
    public AuthService(UsuarioDAO usuarioDAO) {
        this.usuarioDAO = Objects.requireNonNull(usuarioDAO, "usuarioDAO no puede ser nulo");
    }

    /**
     * Valida los datos de registro, normaliza el email a minúsculas, hashea la
     * contraseña, persiste el usuario y crea una sesión activa.
     *
     * @param dto Datos del formulario de registro.
     * @return Respuesta con el token de sesión y los datos del usuario creado.
     * @throws IllegalArgumentException Si faltan campos o el email ya está registrado.
     * @throws SQLException             Si ocurre un error de persistencia.
     */
    public AuthResponseDTO registrar(RegisterRequestDTO dto) throws SQLException {
        if (dto == null) {
            throw new IllegalArgumentException("Los datos de registro son obligatorios");
        }
        if (dto.getEmail() == null || dto.getEmail().isBlank()) {
            throw new IllegalArgumentException("El email es obligatorio");
        }
        if (dto.getNombre() == null || dto.getNombre().isBlank()) {
            throw new IllegalArgumentException("El nombre es obligatorio");
        }
        if (dto.getPassword() == null || dto.getPassword().isBlank()) {
            throw new IllegalArgumentException("La contraseña es obligatoria");
        }

        String email = normalizarEmail(dto.getEmail());
        String nombre = dto.getNombre().trim();

        Optional<Usuario> existente = usuarioDAO.buscarPorEmail(email);
        if (existente.isPresent()) {
            throw new IllegalArgumentException("Ya existe un usuario registrado con ese email");
        }

        Usuario usuario = new Usuario(email, nombre, PasswordUtil.hashear(dto.getPassword()));
        Usuario guardado;
        try {
            guardado = usuarioDAO.insertarUsuario(usuario);
        } catch (SQLException e) {
            if (CODIGO_DUPLICADO.equals(e.getSQLState())) {
                throw new IllegalArgumentException("Ya existe un usuario registrado con ese email", e);
            }
            throw e;
        }

        String token = SesionManager.crearSesion(guardado.getIdUsuario());
        return new AuthResponseDTO(token, guardado.getIdUsuario(), guardado.getEmail(), guardado.getNombre());
    }

    /**
     * Normaliza el email a minúsculas, verifica la contraseña con PasswordUtil
     * y crea una sesión activa para el usuario.
     *
     * @param dto Credenciales de acceso.
     * @return Respuesta con el token de sesión y los datos del usuario autenticado.
     * @throws IllegalArgumentException Si faltan campos obligatorios.
     * @throws SecurityException         Si el email o la contraseña son incorrectos.
     * @throws SQLException              Si ocurre un error de persistencia.
     */
    public AuthResponseDTO login(LoginRequestDTO dto) throws SQLException {
        if (dto == null) {
            throw new IllegalArgumentException("Los datos de acceso son obligatorios");
        }
        if (dto.getEmail() == null || dto.getEmail().isBlank()) {
            throw new IllegalArgumentException("El email es obligatorio");
        }
        if (dto.getPassword() == null || dto.getPassword().isBlank()) {
            throw new IllegalArgumentException("La contraseña es obligatoria");
        }

        String email = normalizarEmail(dto.getEmail());
        Optional<Usuario> opcional = usuarioDAO.buscarPorEmail(email);
        if (opcional.isEmpty()) {
            throw new SecurityException("Credenciales incorrectas");
        }

        Usuario usuario = opcional.get();
        if (!PasswordUtil.verificar(dto.getPassword(), usuario.getPasswordHash())) {
            throw new SecurityException("Credenciales incorrectas");
        }

        String token = SesionManager.crearSesion(usuario.getIdUsuario());
        return new AuthResponseDTO(token, usuario.getIdUsuario(), usuario.getEmail(), usuario.getNombre());
    }

    /**
     * Cierra la sesión asociada al token indicado.
     *
     * @param token Token de sesión a invalidar.
     */
    public void logout(String token) {
        SesionManager.cerrarSesion(token);
    }

    private String normalizarEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}
