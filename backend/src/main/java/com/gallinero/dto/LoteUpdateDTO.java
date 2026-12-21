package com.gallinero.dto;

import java.time.LocalDate;

/**
 * DTO de entrada para la actualización parcial de un lote mediante la API REST.
 */
public class LoteUpdateDTO {

    private LocalDate fechaNacimiento;
    private Integer cantidadGallinasInicial;
    private Integer cantGallinasActual;
    private String raza;

    /**
     * Constructor por defecto requerido por Gson para la deserialización JSON.
     */
    public LoteUpdateDTO() {
    }

    public LocalDate getFechaNacimiento() {
        return fechaNacimiento;
    }

    public void setFechaNacimiento(LocalDate fechaNacimiento) {
        this.fechaNacimiento = fechaNacimiento;
    }

    public Integer getCantidadGallinasInicial() {
        return cantidadGallinasInicial;
    }

    public void setCantidadGallinasInicial(Integer cantidadGallinasInicial) {
        this.cantidadGallinasInicial = cantidadGallinasInicial;
    }

    public Integer getCantGallinasActual() {
        return cantGallinasActual;
    }

    public void setCantGallinasActual(Integer cantGallinasActual) {
        this.cantGallinasActual = cantGallinasActual;
    }

    public String getRaza() {
        return raza;
    }

    public void setRaza(String raza) {
        this.raza = raza;
    }
}
