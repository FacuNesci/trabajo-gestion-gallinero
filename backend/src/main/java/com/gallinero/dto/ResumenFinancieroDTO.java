package com.gallinero.dto;

import java.math.BigDecimal;

/**
 * DTO de salida con los totales consolidados de ingresos, egresos y balance.
 */
public class ResumenFinancieroDTO {

    private BigDecimal totalIngresosVentas;
    private BigDecimal totalEgresosAlimento;
    private Integer totalKilogramosAlimento;
    private BigDecimal totalGastosGenerales;
    private BigDecimal totalEgresosVacunacion;
    private BigDecimal totalEgresos;
    private BigDecimal balanceNeto;

    /**
     * Constructor por defecto.
     */
    public ResumenFinancieroDTO() {
    }

    /**
     * Construye un DTO con los totales calculados.
     *
     * @param totalIngresosVentas     Total de ingresos por ventas confirmadas.
     * @param totalEgresosAlimento    Total gastado en compras de alimento.
     * @param totalKilogramosAlimento Total de kilogramos de alimento comprados.
     * @param totalGastosGenerales    Total gastado en gastos generales.
     * @param totalEgresosVacunacion Total gastado en vacunaciones.
     * @param totalEgresos            Suma de egresos de alimento, gastos generales y vacunación.
     * @param balanceNeto             Diferencia entre ingresos por ventas y egresos totales.
     */
    public ResumenFinancieroDTO(BigDecimal totalIngresosVentas, BigDecimal totalEgresosAlimento,
                                Integer totalKilogramosAlimento, BigDecimal totalGastosGenerales,
                                BigDecimal totalEgresosVacunacion, BigDecimal totalEgresos, BigDecimal balanceNeto) {
        this.totalIngresosVentas = totalIngresosVentas;
        this.totalEgresosAlimento = totalEgresosAlimento;
        this.totalKilogramosAlimento = totalKilogramosAlimento;
        this.totalGastosGenerales = totalGastosGenerales;
        this.totalEgresosVacunacion = totalEgresosVacunacion;
        this.totalEgresos = totalEgresos;
        this.balanceNeto = balanceNeto;
    }

    public BigDecimal getTotalIngresosVentas() {
        return totalIngresosVentas;
    }

    public void setTotalIngresosVentas(BigDecimal totalIngresosVentas) {
        this.totalIngresosVentas = totalIngresosVentas;
    }

    public BigDecimal getTotalEgresosAlimento() {
        return totalEgresosAlimento;
    }

    public void setTotalEgresosAlimento(BigDecimal totalEgresosAlimento) {
        this.totalEgresosAlimento = totalEgresosAlimento;
    }

    public Integer getTotalKilogramosAlimento() {
        return totalKilogramosAlimento;
    }

    public void setTotalKilogramosAlimento(Integer totalKilogramosAlimento) {
        this.totalKilogramosAlimento = totalKilogramosAlimento;
    }

    public BigDecimal getTotalGastosGenerales() {
        return totalGastosGenerales;
    }

    public void setTotalGastosGenerales(BigDecimal totalGastosGenerales) {
        this.totalGastosGenerales = totalGastosGenerales;
    }

    public BigDecimal getTotalEgresosVacunacion() {
        return totalEgresosVacunacion;
    }

    public void setTotalEgresosVacunacion(BigDecimal totalEgresosVacunacion) {
        this.totalEgresosVacunacion = totalEgresosVacunacion;
    }

    public BigDecimal getTotalEgresos() {
        return totalEgresos;
    }

    public void setTotalEgresos(BigDecimal totalEgresos) {
        this.totalEgresos = totalEgresos;
    }

    public BigDecimal getBalanceNeto() {
        return balanceNeto;
    }

    public void setBalanceNeto(BigDecimal balanceNeto) {
        this.balanceNeto = balanceNeto;
    }
}
