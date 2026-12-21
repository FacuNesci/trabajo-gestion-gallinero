package com.gallinero.dto;

import java.math.BigDecimal;

/**
 * DTO de salida para una fila de la vista de ingresos mensuales.
 */
public class IngresosMensualesDTO {

    private Integer anio;
    private Integer mes;
    private Integer cantidadPedidos;
    private BigDecimal totalIngresos;
    private BigDecimal totalMaples;

    /**
     * Constructor por defecto.
     */
    public IngresosMensualesDTO() {
    }

    /**
     * Construye un DTO con los valores de una fila de la vista.
     *
     * @param anio            Año del período.
     * @param mes             Mes del período.
     * @param cantidadPedidos Cantidad de pedidos del período.
     * @param totalIngresos   Total de ingresos del período.
     * @param totalMaples     Total de maples vendidos del período.
     */
    public IngresosMensualesDTO(Integer anio, Integer mes, Integer cantidadPedidos,
                                BigDecimal totalIngresos, BigDecimal totalMaples) {
        this.anio = anio;
        this.mes = mes;
        this.cantidadPedidos = cantidadPedidos;
        this.totalIngresos = totalIngresos;
        this.totalMaples = totalMaples;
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

    public Integer getCantidadPedidos() {
        return cantidadPedidos;
    }

    public void setCantidadPedidos(Integer cantidadPedidos) {
        this.cantidadPedidos = cantidadPedidos;
    }

    public BigDecimal getTotalIngresos() {
        return totalIngresos;
    }

    public void setTotalIngresos(BigDecimal totalIngresos) {
        this.totalIngresos = totalIngresos;
    }

    public BigDecimal getTotalMaples() {
        return totalMaples;
    }

    public void setTotalMaples(BigDecimal totalMaples) {
        this.totalMaples = totalMaples;
    }
}
