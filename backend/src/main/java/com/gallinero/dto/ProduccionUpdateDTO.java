package com.gallinero.dto;

import java.math.BigDecimal;

/**
 * DTO de entrada para la actualización parcial de un registro de producción.
 */
public class ProduccionUpdateDTO {

    private Integer cantidadHuevos;
    private BigDecimal cantidadMaples;
    private BigDecimal maplesJumbo;
    private BigDecimal maplesExtra;
    private BigDecimal maplesGrande;
    private BigDecimal maplesMediano;
    private BigDecimal maplesMedianito;
    private BigDecimal maplesPrepostura;

    /**
     * Constructor por defecto requerido para la deserialización JSON (Gson).
     */
    public ProduccionUpdateDTO() {
    }

    public Integer getCantidadHuevos() {
        return cantidadHuevos;
    }

    public void setCantidadHuevos(Integer cantidadHuevos) {
        this.cantidadHuevos = cantidadHuevos;
    }

    public BigDecimal getCantidadMaples() {
        return cantidadMaples;
    }

    public void setCantidadMaples(BigDecimal cantidadMaples) {
        this.cantidadMaples = cantidadMaples;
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
