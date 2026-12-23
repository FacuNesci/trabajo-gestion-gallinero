package com.gallinero.dto;

import java.time.LocalDate;

/**
 * DTO de salida para un punto de la curva de postura real e ideal de un lote.
 */
public class PuntoCurvaPosturaDTO {

    private LocalDate fechaProduccion;
    private Integer semanaVida;
    private Double posturaReal;
    private Double posturaIdeal;
    private Double diferencia;
    private String estado;

    /**
     * Constructor por defecto.
     */
    public PuntoCurvaPosturaDTO() {
    }

    /**
     * Construye un punto de la curva de postura.
     *
     * @param fechaProduccion Fecha de la producción registrada, o null para puntos de referencia sin registro real.
     * @param semanaVida      Semana de vida del lote.
     * @param posturaReal     Porcentaje de postura real, o null si no hay registro.
     * @param posturaIdeal    Porcentaje de postura ideal esperado.
     * @param diferencia      Diferencia entre postura real e ideal, o null si no hay registro real.
     * @param estado          Estado de la evaluación.
     */
    public PuntoCurvaPosturaDTO(LocalDate fechaProduccion, Integer semanaVida, Double posturaReal,
                                Double posturaIdeal, Double diferencia, String estado) {
        this.fechaProduccion = fechaProduccion;
        this.semanaVida = semanaVida;
        this.posturaReal = posturaReal;
        this.posturaIdeal = posturaIdeal;
        this.diferencia = diferencia;
        this.estado = estado;
    }

    public LocalDate getFechaProduccion() {
        return fechaProduccion;
    }

    public void setFechaProduccion(LocalDate fechaProduccion) {
        this.fechaProduccion = fechaProduccion;
    }

    public Integer getSemanaVida() {
        return semanaVida;
    }

    public void setSemanaVida(Integer semanaVida) {
        this.semanaVida = semanaVida;
    }

    public Double getPosturaReal() {
        return posturaReal;
    }

    public void setPosturaReal(Double posturaReal) {
        this.posturaReal = posturaReal;
    }

    public Double getPosturaIdeal() {
        return posturaIdeal;
    }

    public void setPosturaIdeal(Double posturaIdeal) {
        this.posturaIdeal = posturaIdeal;
    }

    public Double getDiferencia() {
        return diferencia;
    }

    public void setDiferencia(Double diferencia) {
        this.diferencia = diferencia;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }
}
