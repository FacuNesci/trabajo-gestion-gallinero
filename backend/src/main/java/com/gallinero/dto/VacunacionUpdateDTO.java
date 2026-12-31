package com.gallinero.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * DTO de entrada para la actualización parcial de una vacunación.
 */
public class VacunacionUpdateDTO {

    private Integer nroLote;
    private LocalDate fechaVacunacion;
    private String tipoVacuna;
    private String dosisOVia;
    private LocalDate proximaFecha;
    private String observaciones;
    private BigDecimal monto;

    /**
     * Constructor por defecto requerido para la deserialización JSON (Gson).
     */
    public VacunacionUpdateDTO() {
    }

    public Integer getNroLote() {
        return nroLote;
    }

    public void setNroLote(Integer nroLote) {
        this.nroLote = nroLote;
    }

    public LocalDate getFechaVacunacion() {
        return fechaVacunacion;
    }

    public void setFechaVacunacion(LocalDate fechaVacunacion) {
        this.fechaVacunacion = fechaVacunacion;
    }

    public String getTipoVacuna() {
        return tipoVacuna;
    }

    public void setTipoVacuna(String tipoVacuna) {
        this.tipoVacuna = tipoVacuna;
    }

    public String getDosisOVia() {
        return dosisOVia;
    }

    public void setDosisOVia(String dosisOVia) {
        this.dosisOVia = dosisOVia;
    }

    public LocalDate getProximaFecha() {
        return proximaFecha;
    }

    public void setProximaFecha(LocalDate proximaFecha) {
        this.proximaFecha = proximaFecha;
    }

    public String getObservaciones() {
        return observaciones;
    }

    public void setObservaciones(String observaciones) {
        this.observaciones = observaciones;
    }

    public BigDecimal getMonto() {
        return monto;
    }

    public void setMonto(BigDecimal monto) {
        this.monto = monto;
    }
}
