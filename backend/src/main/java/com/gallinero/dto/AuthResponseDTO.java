package com.gallinero.dto;

/**
 * DTO de salida con el token de sesión y los datos públicos del usuario autenticado.
 */
public class AuthResponseDTO {

    private String token;
    private int idUsuario;
    private String email;
    private String nombre;

    /**
     * Constructor por defecto requerido por Gson para la serialización JSON.
     */
    public AuthResponseDTO() {
    }

    /**
     * Constructor completo con los datos de la sesión recién creada.
     *
     * @param token     Token UUID de la sesión activa.
     * @param idUsuario Identificador único del usuario.
     * @param email     Correo electrónico del usuario.
     * @param nombre    Nombre visible del usuario.
     */
    public AuthResponseDTO(String token, int idUsuario, String email, String nombre) {
        this.token = token;
        this.idUsuario = idUsuario;
        this.email = email;
        this.nombre = nombre;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public int getIdUsuario() {
        return idUsuario;
    }

    public void setIdUsuario(int idUsuario) {
        this.idUsuario = idUsuario;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }
}
