package com.gallinero.dto;

import java.math.BigDecimal;

/**
 * DTO de salida para una fila de la vista de egresos de alimento mensuales.
 */
public class EgresosAlimentoMensualDTO {

    private Integer anio;
    private Integer mes;
    private Integer cantidadCompras;
    private Integer sumaBolsas;
    private BigDecimal precioAlimentos;

    /**
     * Constructor por defecto.
     */
    public EgresosAlimentoMensualDTO() {
    }

    /**
     * Construye un DTO con los valores de una fila de la vista.
     *
     * @param anio             Año del período.
     * @param mes              Mes del período.
     * @param cantidadCompras  Cantidad de compras del período.
     * @param sumaBolsas       Suma de bolsas compradas en el período.
     * @param precioAlimentos  Total invertido en alimento durante el período.
     */
    public EgresosAlimentoMensualDTO(Integer anio, Integer mes, Integer cantidadCompras,
                                     Integer sumaBolsas, BigDecimal precioAlimentos) {
        this.anio = anio;
        this.mes = mes;
        this.cantidadCompras = cantidadCompras;
        this.sumaBolsas = sumaBolsas;
        this.precioAlimentos = precioAlimentos;
    }

    public Integer getAnio() {
        return anio;
    }

    public void setAnio(Integer anio) {
        this.anio = anio;
    }

    public Integer getMes() {
        return mes;
    }

    public void setMes(Integer mes) {
        this.mes = mes;
    }

    public Integer getCantidadCompras() {
        return cantidadCompras;
    }

    public void setCantidadCompras(Integer cantidadCompras) {
        this.cantidadCompras = cantidadCompras;
    }

    public Integer getSumaBolsas() {
        return sumaBolsas;
    }

    public void setSumaBolsas(Integer sumaBolsas) {
        this.sumaBolsas = sumaBolsas;
    }

    public BigDecimal getPrecioAlimentos() {
        return precioAlimentos;
    }

    public void setPrecioAlimentos(BigDecimal precioAlimentos) {
        this.precioAlimentos = precioAlimentos;
    }
}
