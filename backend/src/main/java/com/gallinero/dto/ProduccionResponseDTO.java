package com.gallinero.dto;

import com.gallinero.model.Produccion;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * DTO de salida para serializar un registro de producción diaria en formato JSON.
 */
public class ProduccionResponseDTO {

    private LocalDate fechaProduccion;
    private int nroLote;
    private BigDecimal cantidadMaples;
    private int cantidadHuevos;
    private int huevosJumbo;
    private int huevosExtra;
    private int huevosGrande;
    private int huevosMediano;
    private int huevosMedianito;
    private int huevosPrepostura;

    /**
     * Constructor por defecto.
     */
    public ProduccionResponseDTO() {
    }

    /**
     * Construye un DTO de respuesta a partir de una entidad {@link Produccion}.
     *
     * @param produccion Entidad de dominio a convertir.
     * @return Instancia de {@link ProduccionResponseDTO} con los datos mapeados,
     *         o {@code null} si la entidad recibida es nula.
     */
    public static ProduccionResponseDTO desdeEntidad(Produccion produccion) {
        if (produccion == null) {
            return null;
        }
        ProduccionResponseDTO dto = new ProduccionResponseDTO();
        dto.setFechaProduccion(produccion.getFechaProduccion());
        dto.setNroLote(produccion.getNroLote());
        dto.setCantidadMaples(produccion.getCantidadMaples());
        dto.setCantidadHuevos(produccion.getCantidadHuevos());
        dto.setHuevosJumbo(produccion.getHuevosJumbo());
        dto.setHuevosExtra(produccion.getHuevosExtra());
        dto.setHuevosGrande(produccion.getHuevosGrande());
        dto.setHuevosMediano(produccion.getHuevosMediano());
        dto.setHuevosMedianito(produccion.getHuevosMedianito());
        dto.setHuevosPrepostura(produccion.getHuevosPrepostura());
        return dto;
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

    public int getHuevosJumbo() {
        return huevosJumbo;
    }

    public void setHuevosJumbo(int huevosJumbo) {
        this.huevosJumbo = huevosJumbo;
    }

    public int getHuevosExtra() {
        return huevosExtra;
    }

    public void setHuevosExtra(int huevosExtra) {
        this.huevosExtra = huevosExtra;
    }

    public int getHuevosGrande() {
        return huevosGrande;
    }

    public void setHuevosGrande(int huevosGrande) {
        this.huevosGrande = huevosGrande;
    }

    public int getHuevosMediano() {
        return huevosMediano;
    }

    public void setHuevosMediano(int huevosMediano) {
        this.huevosMediano = huevosMediano;
    }

    public int getHuevosMedianito() {
        return huevosMedianito;
    }

    public void setHuevosMedianito(int huevosMedianito) {
        this.huevosMedianito = huevosMedianito;
    }

    public int getHuevosPrepostura() {
        return huevosPrepostura;
    }

    public void setHuevosPrepostura(int huevosPrepostura) {
        this.huevosPrepostura = huevosPrepostura;
    }
}
