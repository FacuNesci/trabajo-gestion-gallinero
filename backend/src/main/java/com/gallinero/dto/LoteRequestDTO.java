package com.gallinero.dto;

import java.time.LocalDate;

/**
 * DTO de entrada para registrar un nuevo lote mediante la API REST.
 */
public class LoteRequestDTO {

    private int nroLote;
    private LocalDate fechaNacimiento;
    private int cantidadGallinasInicial;
    private Integer cantGallinasActual;
    private String raza;

    /**
     * Constructor por defecto requerido por Gson para la deserialización JSON.
     */
    public LoteRequestDTO() {
    }

    public int getNroLote() {
        return nroLote;
    }

    public void setNroLote(int nroLote) {
        this.nroLote = nroLote;
    }

    public LocalDate getFechaNacimiento() {
        return fechaNacimiento;
    }

    public void setFechaNacimiento(LocalDate fechaNacimiento) {
        this.fechaNacimiento = fechaNacimiento;
    }

    public int getCantidadGallinasInicial() {
        return cantidadGallinasInicial;
    }

    public void setCantidadGallinasInicial(int cantidadGallinasInicial) {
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