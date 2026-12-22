package com.gallinero.model;

import java.time.LocalDateTime;

/**
 * Representa un usuario del sistema de gestión avícola.
 * Corresponde a la entidad gallinero.usuario en la base de datos.
 */
public class Usuario {

    private int idUsuario;
    private String email;
    private String nombre;
    private String passwordHash;
    private LocalDateTime fechaCreacion;

    /**
     * Constructor por defecto sin argumentos.
     */
    public Usuario() {
    }

    /**
     * Constructor para instanciar un usuario antes de ser persistido.
     *
     * @param email        Correo electrónico del usuario.
     * @param nombre       Nombre visible del usuario.
     * @param passwordHash Hash de la contraseña generado por PasswordUtil.
     */
    public Usuario(String email, String nombre, String passwordHash) {
        this.email = email;
        this.nombre = nombre;
        this.passwordHash = passwordHash;
    }

    /**
     * Constructor completo para reconstruir un usuario recuperado desde la base de datos.
     *
     * @param idUsuario     Identificador único autogenerado del usuario.
     * @param email         Correo electrónico del usuario.
     * @param nombre        Nombre visible del usuario.
     * @param passwordHash  Hash de la contraseña generado por PasswordUtil.
     * @param fechaCreacion Fecha y hora de creación del registro.
     */
    public Usuario(int idUsuario, String email, String nombre, String passwordHash, LocalDateTime fechaCreacion) {
        this.idUsuario = idUsuario;
        this.email = email;
        this.nombre = nombre;
        this.passwordHash = passwordHash;
        this.fechaCreacion = fechaCreacion;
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

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public LocalDateTime getFechaCreacion() {
        return fechaCreacion;
    }

    public void setFechaCreacion(LocalDateTime fechaCreacion) {
        this.fechaCreacion = fechaCreacion;
    }
}
