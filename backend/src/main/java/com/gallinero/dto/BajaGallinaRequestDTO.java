package com.gallinero.dto;

import java.time.LocalDate;

/**
 * DTO de entrada para recibir los datos de una baja de gallinas en formato JSON.
 */
public class BajaGallinaRequestDTO {

    private int nroLote;
    private LocalDate fechaBaja;
    private int cantidadBajas;
    private String motivo;

    /**
     * Constructor por defecto requerido para la deserialización JSON (Gson).
     */
    public BajaGallinaRequestDTO() {
    }

    public int getNroLote() {
        return nroLote;
    }

    public void setNroLote(int nroLote) {
        this.nroLote = nroLote;
    }

    public LocalDate getFechaBaja() {
        return fechaBaja;
    }

    public void setFechaBaja(LocalDate fechaBaja) {
        this.fechaBaja = fechaBaja;
    }

    public int getCantidadBajas() {
        return cantidadBajas;
    }

    public void setCantidadBajas(int cantidadBajas) {
        this.cantidadBajas = cantidadBajas;
    }

    public String getMotivo() {
        return motivo;
    }

    public void setMotivo(String motivo) {
        this.motivo = motivo;
    }
}