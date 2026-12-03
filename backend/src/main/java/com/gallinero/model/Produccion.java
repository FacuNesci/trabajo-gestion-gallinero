package com.gallinero.model;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Representa el registro diario de recolección y clasificación de huevos de un lote.
 * <p>
 * Mapea la entidad {@code gallinero.produccion} de la base de datos (clave primaria
 * compuesta por {@code fechaProduccion} y {@code nroLote}). Los totales clasificados
 * por tamaño no pueden superar {@code cantidadHuevos}, y {@code cantidadMaples}
 * equivale a los huevos recolectados divididos por 30.
 * </p>
 */
public class Produccion {

    private LocalDate fechaProduccion;
    private int nroLote;
    private BigDecimal cantidadMaples;
    private int cantidadHuevos;
    private int cantidadJumbo;
    private int cantidadExtra;
    private int cantidadGrande;
    private int cantidadMediano;
    private int cantidadMedianito;
    private int cantidadPrepostura;

    /**
     * Constructor por defecto requerido para la deserialización JSON (Gson).
     */
    public Produccion(){
    }

    /**
     * Construye un registro de producción diaria con todos sus atributos.
     *
     * @param fechaProduccion    Fecha de recolección (no anterior al nacimiento del lote).
     * @param nroLote            Número del lote al que pertenece la producción.
     * @param cantidadMaples     Cantidad equivalente en maples de 30 huevos ({@code BigDecimal.ZERO} para cálculo automático por trigger).
     * @param cantidadHuevos     Total de huevos recolectados en la jornada.
     * @param cantidadJumbo      Huevos clasificados como jumbo.
     * @param cantidadExtra      Huevos clasificados como extra.
     * @param cantidadGrande     Huevos clasificados como grande.
     * @param cantidadMediano    Huevos clasificados como mediano.
     * @param cantidadMedianito  Huevos clasificados como medianito.
     * @param cantidadPrepostura Huevos clasificados como prepostura.
     */
    public Produccion(LocalDate fechaProduccion, int nroLote, BigDecimal cantidadMaples, int cantidadHuevos,
                      int cantidadJumbo, int cantidadExtra, int cantidadGrande, int cantidadMediano,
                      int cantidadMedianito, int cantidadPrepostura){
        this.fechaProduccion = fechaProduccion;
        this.nroLote = nroLote;
        this.cantidadMaples = cantidadMaples;
        this.cantidadHuevos = cantidadHuevos;
        this.cantidadJumbo = cantidadJumbo;
        this.cantidadExtra = cantidadExtra;
        this.cantidadGrande = cantidadGrande;
        this.cantidadMediano = cantidadMediano;
        this.cantidadMedianito = cantidadMedianito;
        this.cantidadPrepostura = cantidadPrepostura;
    }

    public LocalDate getFechaProduccion(){
        return fechaProduccion;
    }

    public void setFechaProduccion(LocalDate fechaProduccion){
        this.fechaProduccion = fechaProduccion;
    }

    public int getNroLote(){
        return nroLote;
    }

    public void setNroLote(int nroLote){
        this.nroLote = nroLote;
    }

    public BigDecimal getCantidadMaples(){
        return cantidadMaples;
    }

    public void setCantidadMaples(BigDecimal cantidadMaples){
        this.cantidadMaples = cantidadMaples;
    }

    public int getCantidadHuevos(){
        return cantidadHuevos;
    }

    public void setCantidadHuevos(int cantidadHuevos){
        this.cantidadHuevos = cantidadHuevos;
    }

    public int getCantidadJumbo(){
        return cantidadJumbo;
    }

    public void setCantidadJumbo(int cantidadJumbo){
        this.cantidadJumbo = cantidadJumbo;
    }

    public int getCantidadExtra(){
        return cantidadExtra;
    }

    public void setCantidadExtra(int cantidadExtra){
        this.cantidadExtra = cantidadExtra;
    }

    public int getCantidadGrande(){
        return cantidadGrande;
    }

    public void setCantidadGrande(int cantidadGrande){
        this.cantidadGrande = cantidadGrande;
    }

    public int getCantidadMediano(){
        return cantidadMediano;
    }

    public void setCantidadMediano(int cantidadMediano){
        this.cantidadMediano = cantidadMediano;
    }

    public int getCantidadMedianito(){
        return cantidadMedianito;
    }

    public void setCantidadMedianito(int cantidadMedianito){
        this.cantidadMedianito = cantidadMedianito;
    }

    public int getCantidadPrepostura(){
        return cantidadPrepostura;
    }

    public void setCantidadPrepostura(int cantidadPrepostura){
        this.cantidadPrepostura = cantidadPrepostura;
    }

    @Override
    public String toString() {
        return "Produccion{" +
                "fechaProduccion=" + fechaProduccion +
                ", nroLote=" + nroLote +
                ", cantidadMaples=" + cantidadMaples +
                ", cantidadHuevos=" + cantidadHuevos +
                ", cantidadJumbo=" + cantidadJumbo +
                ", cantidadExtra=" + cantidadExtra +
                ", cantidadGrande=" + cantidadGrande +
                ", cantidadMediano=" + cantidadMediano +
                ", cantidadMedianito=" + cantidadMedianito +
                ", cantidadPrepostura=" + cantidadPrepostura +
                '}';
    }
}