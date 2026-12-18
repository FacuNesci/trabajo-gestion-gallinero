package com.gallinero.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * DTO de entrada para recibir los datos de un registro de producción diaria en formato JSON.
 */
public class ProduccionRequestDTO {

    private LocalDate fechaProduccion;
    private int nroLote;
    private BigDecimal cantidadMaples;
    private int cantidadHuevos;
    private BigDecimal maplesJumbo;
    private BigDecimal maplesExtra;
    private BigDecimal maplesGrande;
    private BigDecimal maplesMediano;
    private BigDecimal maplesMedianito;
    private BigDecimal maplesPrepostura;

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

    public BigDecimal getCantidadMaples() {
        return cantidadMaples;
    }

    public void setCantidadMaples(BigDecimal cantidadMaples) {
        this.cantidadMaples = cantidadMaples;
    }

    public int getCantidadHuevos() {
        return cantidadHuevos;
    }

    public void setCantidadHuevos(int cantidadHuevos) {
        this.cantidadHuevos = cantidadHuevos;
    }

    public BigDecimal getMaplesJumbo() {
        return maplesJumbo;
    }

    public void setMaplesJumbo(BigDecimal maplesJumbo) {
        this.maplesJumbo = maplesJumbo;
    }

    public BigDecimal getMaplesExtra() {
        return maplesExtra;
    }

    public void setMaplesExtra(BigDecimal maplesExtra) {
        this.maplesExtra = maplesExtra;
    }

    public BigDecimal getMaplesGrande() {
        return maplesGrande;
    }

    public void setMaplesGrande(BigDecimal maplesGrande) {
        this.maplesGrande = maplesGrande;
    }

    public BigDecimal getMaplesMediano() {
        return maplesMediano;
    }

    public void setMaplesMediano(BigDecimal maplesMediano) {
        this.maplesMediano = maplesMediano;
    }

    public BigDecimal getMaplesMedianito() {
        return maplesMedianito;
    }

    public void setMaplesMedianito(BigDecimal maplesMedianito) {
        this.maplesMedianito = maplesMedianito;
    }

    public BigDecimal getMaplesPrepostura() {
        return maplesPrepostura;
    }

    public void setMaplesPrepostura(BigDecimal maplesPrepostura) {
        this.maplesPrepostura = maplesPrepostura;
    }
}