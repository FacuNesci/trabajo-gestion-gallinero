package com.gallinero.model;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Representa un registro de vacunación o aplicación sanitaria realizada sobre un lote de gallinas.
 * Corresponde a la entidad {@code gallinero.vacunacion} en la base de datos.
 */
public class Vacunacion {
    private int idVacunacion;
    private int nroLote;
    private LocalDate fechaVacunacion;
    private String tipoVacuna;
    private String dosisOVia;
    private LocalDate proximaFecha;
    private String observaciones;
    private BigDecimal monto;

    /**
     * Constructor por defecto sin argumentos.
     */
    public Vacunacion() {
    }

    /**
     * Constructor para instanciar una vacunación nueva antes de ser persistida en la base de datos
     * (sin identificador autogenerado).
     *
     * @param nroLote         Número identificador del lote vacunado.
     * @param fechaVacunacion Fecha en la que se aplicó la vacuna.
     * @param tipoVacuna      Nombre o tipo de la vacuna aplicada.
     * @param dosisOVia       Dosis suministrada o vía de administración (ej. agua de bebida, inyectable).
     * @param proximaFecha    Fecha programada para el próximo refuerzo, o {@code null} si no aplica.
     * @param observaciones   Notas o comentarios adicionales sobre la aplicación.
     * @param monto           Costo de la aplicación sanitaria.
     */
    public Vacunacion(int nroLote, LocalDate fechaVacunacion, String tipoVacuna, String dosisOVia, LocalDate proximaFecha, String observaciones, BigDecimal monto) {
        this.nroLote = nroLote;
        this.fechaVacunacion = fechaVacunacion;
        this.tipoVacuna = tipoVacuna;
        this.dosisOVia = dosisOVia;
        this.proximaFecha = proximaFecha;
        this.observaciones = observaciones;
        this.monto = monto;
    }

    /**
     * Constructor completo para reconstruir un registro de vacunación recuperado desde la base de datos.
     *
     * @param idVacunacion    Identificador único autogenerado del registro de vacunación.
     * @param nroLote         Número identificador del lote vacunado.
     * @param fechaVacunacion Fecha en la que se aplicó la vacuna.
     * @param tipoVacuna      Nombre o tipo de la vacuna aplicada.
     * @param dosisOVia       Dosis suministrada o vía de administración.
     * @param proximaFecha    Fecha programada para el próximo refuerzo, o {@code null} si no aplica.
     * @param observaciones   Notas o comentarios adicionales sobre la aplicación.
     * @param monto           Costo de la aplicación sanitaria.
     */
    public Vacunacion(int idVacunacion, int nroLote, LocalDate fechaVacunacion, String tipoVacuna, String dosisOVia, LocalDate proximaFecha, String observaciones, BigDecimal monto) {
        this.idVacunacion = idVacunacion;
        this.nroLote = nroLote;
        this.fechaVacunacion = fechaVacunacion;
        this.tipoVacuna = tipoVacuna;
        this.dosisOVia = dosisOVia;
        this.proximaFecha = proximaFecha;
        this.observaciones = observaciones;
        this.monto = monto;
    }

    public int getIdVacunacion() {
        return idVacunacion;
    }

    public void setIdVacunacion(int idVacunacion) {
        this.idVacunacion = idVacunacion;
    }

    public int getNroLote() {
        return nroLote;
    }

    public void setNroLote(int nroLote) {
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

    @Override
    public String toString() {
        return "Vacunacion{" +
                "idVacunacion=" + idVacunacion +
                ", nroLote=" + nroLote +
                ", fechaVacunacion=" + fechaVacunacion +
                ", tipoVacuna='" + tipoVacuna + '\'' +
                ", dosisOVia='" + dosisOVia + '\'' +
                ", proximaFecha=" + proximaFecha +
                ", observaciones='" + observaciones + '\'' +
                ", monto=" + monto +
                '}';
    }
}