package com.gallinero.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * DTO de salida para una fila de la vista de resumen productivo por lote.
 */
public class ResumenProductivoLoteDTO {

    private Integer nroLote;
    private LocalDate fechaNacimiento;
    private String raza;
    private Integer cantidadGallinasInicial;
    private Integer cantGallinasActual;
    private Integer cantRegistrados;
    private Integer cantHuvos;
    private BigDecimal cantMaples;
    private BigDecimal promedioHuevos;

    /**
     * Constructor por defecto.
     */
    public ResumenProductivoLoteDTO() {
    }

    /**
     * Construye un DTO con los valores de una fila de la vista.
     *
     * @param nroLote                  Número de lote.
     * @param fechaNacimiento           Fecha de nacimiento del lote.
     * @param raza                      Raza del lote.
     * @param cantidadGallinasInicial   Cantidad inicial de gallinas.
     * @param cantGallinasActual        Cantidad actual de gallinas.
     * @param cantRegistrados           Cantidad de registros productivos.
     * @param cantHuvos                 Cantidad total de huevos.
     * @param cantMaples                Cantidad total de maples.
     * @param promedioHuevos            Promedio de huevos por registro.
     */
    public ResumenProductivoLoteDTO(Integer nroLote, LocalDate fechaNacimiento, String raza,
                                    Integer cantidadGallinasInicial, Integer cantGallinasActual,
                                    Integer cantRegistrados, Integer cantHuvos,
                                    BigDecimal cantMaples, BigDecimal promedioHuevos) {
        this.nroLote = nroLote;
        this.fechaNacimiento = fechaNacimiento;
        this.raza = raza;
        this.cantidadGallinasInicial = cantidadGallinasInicial;
        this.cantGallinasActual = cantGallinasActual;
        this.cantRegistrados = cantRegistrados;
        this.cantHuvos = cantHuvos;
        this.cantMaples = cantMaples;
        this.promedioHuevos = promedioHuevos;
    }

    public Integer getNroLote() {
        return nroLote;
    }

    public void setNroLote(Integer nroLote) {
        this.nroLote = nroLote;
    }

    public LocalDate getFechaNacimiento() {
        return fechaNacimiento;
    }

    public void setFechaNacimiento(LocalDate fechaNacimiento) {
        this.fechaNacimiento = fechaNacimiento;
    }

    public String getRaza() {
        return raza;
    }

    public void setRaza(String raza) {
        this.raza = raza;
    }

    public Integer getCantidadGallinasInicial() {
        return cantidadGallinasInicial;
    }

    public void setCantidadGallinasInicial(Integer cantidadGallinasInicial) {
        this.cantidadGallinasInicial = cantidadGallinasInicial;
    }

    public Integer getCantGallinasActual() {
        return cantGallinasActual;
    }

    public void setCantGallinasActual(Integer cantGallinasActual) {
        this.cantGallinasActual = cantGallinasActual;
    }

    public Integer getCantRegistrados() {
        return cantRegistrados;
    }

    public void setCantRegistrados(Integer cantRegistrados) {
        this.cantRegistrados = cantRegistrados;
    }

    public Integer getCantHuvos() {
        return cantHuvos;
    }

    public void setCantHuvos(Integer cantHuvos) {
        this.cantHuvos = cantHuvos;
    }

    public BigDecimal getCantMaples() {
        return cantMaples;
    }

    public void setCantMaples(BigDecimal cantMaples) {
        this.cantMaples = cantMaples;
    }

    public BigDecimal getPromedioHuevos() {
        return promedioHuevos;
    }

    public void setPromedioHuevos(BigDecimal promedioHuevos) {
        this.promedioHuevos = promedioHuevos;
    }
}
