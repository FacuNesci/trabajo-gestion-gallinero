package com.gallinero.model;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Representa el registro diario de recolección y clasificación de huevos de un lote.
 * <p>
 * Mapea la entidad {@code gallinero.produccion} de la base de datos (clave primaria
 * compuesta por {@code fechaProduccion} y {@code nroLote}). Los huevos clasificados
 * por tamaño se expresan en unidades y su suma determina {@code cantidadHuevos};
 * {@code cantidadMaples} equivale a {@code cantidadHuevos / 30}.
 * </p>
 */
public class Produccion {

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
     * Constructor por defecto requerido para la deserialización JSON (Gson).
     */
    public Produccion() {
    }

    /**
     * Construye un registro de producción diaria con todos sus atributos.
     *
     * @param fechaProduccion    Fecha de recolección (no anterior al nacimiento del lote).
     * @param nroLote            Número del lote al que pertenece la producción.
     * @param cantidadMaples     Cantidad de maples equivalente al total de huevos dividido por 30.
     * @param cantidadHuevos     Total de huevos recolectados en la jornada.
     * @param huevosJumbo        Huevos clasificados como jumbo.
     * @param huevosExtra        Huevos clasificados como extra.
     * @param huevosGrande       Huevos clasificados como grande.
     * @param huevosMediano      Huevos clasificados como mediano.
     * @param huevosMedianito    Huevos clasificados como medianito.
     * @param huevosPrepostura   Huevos clasificados como prepostura.
     */
    public Produccion(LocalDate fechaProduccion, int nroLote, BigDecimal cantidadMaples, int cantidadHuevos,
                      int huevosJumbo, int huevosExtra, int huevosGrande, int huevosMediano,
                      int huevosMedianito, int huevosPrepostura) {
        this.fechaProduccion = fechaProduccion;
        this.nroLote = nroLote;
        this.cantidadMaples = cantidadMaples;
        this.cantidadHuevos = cantidadHuevos;
        this.huevosJumbo = huevosJumbo;
        this.huevosExtra = huevosExtra;
        this.huevosGrande = huevosGrande;
        this.huevosMediano = huevosMediano;
        this.huevosMedianito = huevosMedianito;
        this.huevosPrepostura = huevosPrepostura;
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

    @Override
    public String toString() {
        return "Produccion{" +
                "fechaProduccion=" + fechaProduccion +
                ", nroLote=" + nroLote +
                ", cantidadMaples=" + cantidadMaples +
                ", cantidadHuevos=" + cantidadHuevos +
                ", huevosJumbo=" + huevosJumbo +
                ", huevosExtra=" + huevosExtra +
                ", huevosGrande=" + huevosGrande +
                ", huevosMediano=" + huevosMediano +
                ", huevosMedianito=" + huevosMedianito +
                ", huevosPrepostura=" + huevosPrepostura +
                '}';
    }
}
