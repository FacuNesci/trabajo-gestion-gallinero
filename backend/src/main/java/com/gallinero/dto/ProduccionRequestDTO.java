package com.gallinero.dto;

import java.time.LocalDate;

/**
 * DTO de entrada para recibir los datos de un registro de producción diaria en formato JSON.
 */
public class ProduccionRequestDTO {

    private LocalDate fechaProduccion;
    private int nroLote;
    private Integer huevosJumbo;
    private Integer huevosExtra;
    private Integer huevosGrande;
    private Integer huevosMediano;
    private Integer huevosMedianito;
    private Integer huevosPrepostura;

    /**
     * Constructor por defecto requerido para la deserialización JSON (Gson).
     */
    public ProduccionRequestDTO() {
    }

    public LocalDate getFechaProduccion() {
        return fechaProduccion;
    }

    public void setFechaProduccion(LocalDate fechaProduccion) {
        this.fechaProduccion = fechaProduccion;
    }

    public int getNroLote() {
        return nroLote;
    }

    public void setNroLote(int nroLote) {
        this.nroLote = nroLote;
    }

    public Integer getHuevosJumbo() {
        return huevosJumbo;
    }

    public void setHuevosJumbo(Integer huevosJumbo) {
        this.huevosJumbo = huevosJumbo;
    }

    public Integer getHuevosExtra() {
        return huevosExtra;
    }

    public void setHuevosExtra(Integer huevosExtra) {
        this.huevosExtra = huevosExtra;
    }

    public Integer getHuevosGrande() {
        return huevosGrande;
    }

    public void setHuevosGrande(Integer huevosGrande) {
        this.huevosGrande = huevosGrande;
    }

    public Integer getHuevosMediano() {
        return huevosMediano;
    }

    public void setHuevosMediano(Integer huevosMediano) {
        this.huevosMediano = huevosMediano;
    }

    public Integer getHuevosMedianito() {
        return huevosMedianito;
    }

    public void setHuevosMedianito(Integer huevosMedianito) {
        this.huevosMedianito = huevosMedianito;
    }

    public Integer getHuevosPrepostura() {
        return huevosPrepostura;
    }

    public void setHuevosPrepostura(Integer huevosPrepostura) {
        this.huevosPrepostura = huevosPrepostura;
    }
}
