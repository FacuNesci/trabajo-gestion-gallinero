package com.gallinero.dto;

/**
 * DTO de entrada para registrar un nuevo usuario mediante la API REST.
 */
public class RegisterRequestDTO {

    private String email;
    private String nombre;
    private String password;

    /**
     * Constructor por defecto requerido por Gson para la deserialización JSON.
     */
    public RegisterRequestDTO() {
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

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}
