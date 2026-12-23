package com.gallinero.service;

import com.gallinero.dto.AuthResponseDTO;
import com.gallinero.dto.LoginRequestDTO;
import com.gallinero.dto.RegisterRequestDTO;
import com.gallinero.model.Usuario;
import com.gallinero.util.PasswordUtil;
import com.gallinero.util.SesionManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class AuthServiceTest {

    private UsuarioDAOStub usuarioDAOStub;
    private AuthService authService;

    @BeforeEach
    public void setUp() {
        usuarioDAOStub = new UsuarioDAOStub();
        authService = new AuthService(usuarioDAOStub);
    }

    @Test
    public void registrarValidoNormalizaEmailGuardaHashYCreaSesion() throws SQLException {
        AuthResponseDTO respuesta = authService.registrar(crearRegistro("  Admin@Gallinero.local ", "  Administrador  ", "Clave123"));

        try {
            assertEquals(1, respuesta.getIdUsuario());
            assertEquals("admin@gallinero.local", respuesta.getEmail());
            assertEquals("Administrador", respuesta.getNombre());
            assertNotNull(respuesta.getToken());
            assertEquals(Integer.valueOf(1), SesionManager.obtenerUsuarioId(respuesta.getToken()));

            Optional<Usuario> guardado = usuarioDAOStub.buscarPorEmail("admin@gallinero.local");
            assertTrue(guardado.isPresent());
            assertTrue(PasswordUtil.verificar("Clave123", guardado.get().getPasswordHash()));
        } finally {
            SesionManager.cerrarSesion(respuesta.getToken());
        }
    }

    @Test
    public void registrarConEmailDuplicadoIgnorandoMayusculasLanzaExcepcion() throws SQLException {
        AuthResponseDTO primera = authService.registrar(crearRegistro("admin@gallinero.local", "Admin", "Clave123"));

        try {
            IllegalArgumentException excepcion = assertThrows(IllegalArgumentException.class, new org.junit.jupiter.api.function.Executable() {
                @Override
                public void execute() throws Throwable {
                    authService.registrar(crearRegistro("ADMIN@GALLINERO.LOCAL", "Otro", "OtraClave"));
                }
            });
            assertEquals("Ya existe un usuario registrado con ese email", excepcion.getMessage());
        } finally {
            SesionManager.cerrarSesion(primera.getToken());
        }
    }

    @Test
    public void registrarConCamposObligatoriosAusentesLanzaExcepcion() {
        assertThrows(IllegalArgumentException.class, new org.junit.jupiter.api.function.Executable() {
            @Override
            public void execute() throws Throwable {
                authService.registrar(null);
            }
        });
        assertThrows(IllegalArgumentException.class, new org.junit.jupiter.api.function.Executable() {
            @Override
            public void execute() throws Throwable {
                authService.registrar(crearRegistro("   ", "Admin", "Clave123"));
            }
        });
        assertThrows(IllegalArgumentException.class, new org.junit.jupiter.api.function.Executable() {
            @Override
            public void execute() throws Throwable {
                authService.registrar(crearRegistro("admin@gallinero.local", "   ", "Clave123"));
            }
        });
        assertThrows(IllegalArgumentException.class, new org.junit.jupiter.api.function.Executable() {
            @Override
            public void execute() throws Throwable {
                authService.registrar(crearRegistro("admin@gallinero.local", "Admin", "   "));
            }
        });
    }

    @Test
    public void loginConCredencialesValidasCreaSesionDelUsuario() throws SQLException {
        AuthResponseDTO registrado = authService.registrar(crearRegistro("admin@gallinero.local", "Admin", "Clave123"));
        LoginRequestDTO login = crearLogin("  ADMIN@GALLINERO.LOCAL ", "Clave123");

        AuthResponseDTO respuesta = authService.login(login);

        try {
            assertEquals(registrado.getIdUsuario(), respuesta.getIdUsuario());
            assertEquals("admin@gallinero.local", respuesta.getEmail());
            assertEquals(Integer.valueOf(registrado.getIdUsuario()), SesionManager.obtenerUsuarioId(respuesta.getToken()));
        } finally {
            SesionManager.cerrarSesion(registrado.getToken());
            SesionManager.cerrarSesion(respuesta.getToken());
        }
    }

    @Test
    public void loginConEmailInexistenteLanzaSecurityException() {
        SecurityException excepcion = assertThrows(SecurityException.class, new org.junit.jupiter.api.function.Executable() {
            @Override
            public void execute() throws Throwable {
                authService.login(crearLogin("invalido@ejemplo.com", "Clave123"));
            }
        });
        assertEquals("Credenciales incorrectas", excepcion.getMessage());
    }

    @Test
    public void loginConClaveIncorrectaLanzaSecurityException() throws SQLException {
        AuthResponseDTO registrado = authService.registrar(crearRegistro("admin@gallinero.local", "Admin", "Clave123"));

        try {
            SecurityException excepcion = assertThrows(SecurityException.class, new org.junit.jupiter.api.function.Executable() {
                @Override
                public void execute() throws Throwable {
                    authService.login(crearLogin("admin@gallinero.local", "ClaveErronea"));
                }
            });
            assertEquals("Credenciales incorrectas", excepcion.getMessage());
        } finally {
            SesionManager.cerrarSesion(registrado.getToken());
        }
    }

    @Test
    public void loginConCamposObligatoriosAusentesLanzaExcepcion() {
        assertThrows(IllegalArgumentException.class, new org.junit.jupiter.api.function.Executable() {
            @Override
            public void execute() throws Throwable {
                authService.login(null);
            }
        });
        assertThrows(IllegalArgumentException.class, new org.junit.jupiter.api.function.Executable() {
            @Override
            public void execute() throws Throwable {
                authService.login(crearLogin("  ", "Clave123"));
            }
        });
        assertThrows(IllegalArgumentException.class, new org.junit.jupiter.api.function.Executable() {
            @Override
            public void execute() throws Throwable {
                authService.login(crearLogin("admin@gallinero.local", "  "));
            }
        });
    }

    @Test
    public void logoutInvalidaLaSesionAsociadaAlToken() throws SQLException {
        AuthResponseDTO registrado = authService.registrar(crearRegistro("admin@gallinero.local", "Admin", "Clave123"));

        authService.logout(registrado.getToken());

        assertNull(SesionManager.obtenerUsuarioId(registrado.getToken()));
    }

    private RegisterRequestDTO crearRegistro(String email, String nombre, String password) {
        RegisterRequestDTO dto = new RegisterRequestDTO();
        dto.setEmail(email);
        dto.setNombre(nombre);
        dto.setPassword(password);
        return dto;
    }

    private LoginRequestDTO crearLogin(String email, String password) {
        LoginRequestDTO dto = new LoginRequestDTO();
        dto.setEmail(email);
        dto.setPassword(password);
        return dto;
    }
}
