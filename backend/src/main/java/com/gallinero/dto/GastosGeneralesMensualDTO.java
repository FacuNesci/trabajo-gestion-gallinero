package com.gallinero.dto;

import java.math.BigDecimal;

/**
 * DTO de salida para una fila de la vista de gastos generales mensuales.
 */
public class GastosGeneralesMensualDTO {

    private Integer anio;
    private Integer mes;
    private Integer cantidadRegistros;
    private BigDecimal totalGastado;

    /**
     * Constructor por defecto.
     */
    public GastosGeneralesMensualDTO() {
    }

    /**
     * Construye un DTO con los valores de una fila de la vista.
     *
     * @param anio              Año del período.
     * @param mes               Mes del período.
     * @param cantidadRegistros Cantidad de registros del período.
     * @param totalGastado      Total gastado en el período.
     */
    public GastosGeneralesMensualDTO(Integer anio, Integer mes, Integer cantidadRegistros,
                                     BigDecimal totalGastado) {
        this.anio = anio;
        this.mes = mes;
        this.cantidadRegistros = cantidadRegistros;
        this.totalGastado = totalGastado;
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

    public Integer getCantidadRegistros() {
        return cantidadRegistros;
    }

    public void setCantidadRegistros(Integer cantidadRegistros) {
        this.cantidadRegistros = cantidadRegistros;
    }

    public BigDecimal getTotalGastado() {
        return totalGastado;
    }

    public void setTotalGastado(BigDecimal totalGastado) {
        this.totalGastado = totalGastado;
    }
}
