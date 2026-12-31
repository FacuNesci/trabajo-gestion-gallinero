package com.gallinero.dto;

/**
 * DTO de entrada para la actualización parcial de un registro de producción.
 */
public class ProduccionUpdateDTO {

    private Integer huevosJumbo;
    private Integer huevosExtra;
    private Integer huevosGrande;
    private Integer huevosMediano;
    private Integer huevosMedianito;
    private Integer huevosPrepostura;

    /**
     * Constructor por defecto requerido para la deserialización JSON (Gson).
     */
    public ProduccionUpdateDTO() {
    }

    public Integer getHuevosJumbo() {
        return huevosJumbo;
    }

    public void setHuevosJumbo(Integer huevosJumbo) {
        this.huevosJumbo = huevosJumbo;
    }

    public Integer getHuevosExtra() {
        return huevosExtra;
    }

    public void setHuevosExtra(Integer huevosExtra) {
        this.huevosExtra = huevosExtra;
    }

    public Integer getHuevosGrande() {
        return huevosGrande;
    }

    public void setHuevosGrande(Integer huevosGrande) {
        this.huevosGrande = huevosGrande;
    }

    public Integer getHuevosMediano() {
        return huevosMediano;
    }

    public void setHuevosMediano(Integer huevosMediano) {
        this.huevosMediano = huevosMediano;
    }

    public Integer getHuevosMedianito() {
        return huevosMedianito;
    }

    public void setHuevosMedianito(Integer huevosMedianito) {
        this.huevosMedianito = huevosMedianito;
    }

    public Integer getHuevosPrepostura() {
        return huevosPrepostura;
    }

    public void setHuevosPrepostura(Integer huevosPrepostura) {
        this.huevosPrepostura = huevosPrepostura;
    }
}
