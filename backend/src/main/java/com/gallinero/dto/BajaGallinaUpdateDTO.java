package com.gallinero.dto;

import java.time.LocalDate;

/**
 * DTO de entrada para la actualización parcial de una baja de gallinas.
 */
public class BajaGallinaUpdateDTO {

    private Integer nroLote;
    private LocalDate fechaBaja;
    private Integer cantidadBajas;
    private String motivo;

    /**
     * Constructor por defecto requerido para la deserialización JSON (Gson).
     */
    public BajaGallinaUpdateDTO() {
    }

    public Integer getNroLote() {
        return nroLote;
    }

    public void setNroLote(Integer nroLote) {
        this.nroLote = nroLote;
    }

    public LocalDate getFechaBaja() {
        return fechaBaja;
    }

    public void setFechaBaja(LocalDate fechaBaja) {
        this.fechaBaja = fechaBaja;
    }

    public Integer getCantidadBajas() {
        return cantidadBajas;
    }

    public void setCantidadBajas(Integer cantidadBajas) {
        this.cantidadBajas = cantidadBajas;
    }

    public String getMotivo() {
        return motivo;
    }

    public void setMotivo(String motivo) {
        this.motivo = motivo;
    }
}
