package com.gallinero.dto;

import java.math.BigDecimal;

/**
 * DTO de salida para una fila de la vista de balance mensual.
 */
public class BalanceMensualDTO {

    private Integer anio;
    private Integer mes;
    private BigDecimal totalIngresos;
    private BigDecimal totalAlimento;
    private BigDecimal totalGastosGenerales;
    private BigDecimal totalVacunacion;
    private BigDecimal balanceNeto;

    /**
     * Constructor por defecto.
     */
    public BalanceMensualDTO() {
    }

    /**
     * Construye un DTO con los valores de una fila de la vista.
     *
     * @param anio                  Año del período.
     * @param mes                   Mes del período.
     * @param totalIngresos         Total de ingresos del período.
     * @param totalAlimento         Total gastado en alimento del período.
     * @param totalGastosGenerales  Total de gastos generales del período.
     * @param totalVacunacion       Total gastado en vacunaciones del período.
     * @param balanceNeto           Balance neto del período.
     */
    public BalanceMensualDTO(Integer anio, Integer mes, BigDecimal totalIngresos,
                             BigDecimal totalAlimento, BigDecimal totalGastosGenerales,
                             BigDecimal totalVacunacion, BigDecimal balanceNeto) {
        this.anio = anio;
        this.mes = mes;
        this.totalIngresos = totalIngresos;
        this.totalAlimento = totalAlimento;
        this.totalGastosGenerales = totalGastosGenerales;
        this.totalVacunacion = totalVacunacion;
        this.balanceNeto = balanceNeto;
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

    public BigDecimal getTotalIngresos() {
        return totalIngresos;
    }

    public void setTotalIngresos(BigDecimal totalIngresos) {
        this.totalIngresos = totalIngresos;
    }

    public BigDecimal getTotalAlimento() {
        return totalAlimento;
    }

    public void setTotalAlimento(BigDecimal totalAlimento) {
        this.totalAlimento = totalAlimento;
    }

    public BigDecimal getTotalGastosGenerales() {
        return totalGastosGenerales;
    }

    public void setTotalGastosGenerales(BigDecimal totalGastosGenerales) {
        this.totalGastosGenerales = totalGastosGenerales;
    }

    public BigDecimal getTotalVacunacion() {
        return totalVacunacion;
    }

    public void setTotalVacunacion(BigDecimal totalVacunacion) {
        this.totalVacunacion = totalVacunacion;
    }

    public BigDecimal getBalanceNeto() {
        return balanceNeto;
    }

    public void setBalanceNeto(BigDecimal balanceNeto) {
        this.balanceNeto = balanceNeto;
    }
}
