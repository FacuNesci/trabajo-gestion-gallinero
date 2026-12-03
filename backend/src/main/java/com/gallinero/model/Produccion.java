package com.gallinero.model;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Representa el registro diario de recolección y clasificación de maples de un lote.
 * <p>
 * Mapea la entidad {@code gallinero.produccion} de la base de datos (clave primaria
 * compuesta por {@code fechaProduccion} y {@code nroLote}). Los totales clasificados
 * por tamaño se expresan en maples y su suma no puede superar {@code cantidadMaples},
 * que equivale a los huevos recolectados divididos por 30.
 * </p>
 */
public class Produccion {

    private LocalDate fechaProduccion;
    private int nroLote;
    private BigDecimal cantidadMaples;
    private int cantidadHuevos;
    private BigDecimal maplesJumbo;
    private BigDecimal maplesExtra;
    private BigDecimal maplesGrande;
    private BigDecimal maplesMediano;
    private BigDecimal maplesMedianito;
    private BigDecimal maplesPrepostura;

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
     * @param maplesJumbo        Maples clasificados como jumbo.
     * @param maplesExtra        Maples clasificados como extra.
     * @param maplesGrande       Maples clasificados como grande.
     * @param maplesMediano      Maples clasificados como mediano.
     * @param maplesMedianito    Maples clasificados como medianito.
     * @param maplesPrepostura   Maples clasificados como prepostura.
     */
    public Produccion(LocalDate fechaProduccion, int nroLote, BigDecimal cantidadMaples, int cantidadHuevos,
                      BigDecimal maplesJumbo, BigDecimal maplesExtra, BigDecimal maplesGrande,
                      BigDecimal maplesMediano, BigDecimal maplesMedianito, BigDecimal maplesPrepostura){
        this.fechaProduccion = fechaProduccion;
        this.nroLote = nroLote;
        this.cantidadMaples = cantidadMaples;
        this.cantidadHuevos = cantidadHuevos;
        this.maplesJumbo = maplesJumbo;
        this.maplesExtra = maplesExtra;
        this.maplesGrande = maplesGrande;
        this.maplesMediano = maplesMediano;
        this.maplesMedianito = maplesMedianito;
        this.maplesPrepostura = maplesPrepostura;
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

    public BigDecimal getMaplesJumbo(){
        return maplesJumbo;
    }

    public void setMaplesJumbo(BigDecimal maplesJumbo){
        this.maplesJumbo = maplesJumbo;
    }

    public BigDecimal getMaplesExtra(){
        return maplesExtra;
    }

    public void setMaplesExtra(BigDecimal maplesExtra){
        this.maplesExtra = maplesExtra;
    }

    public BigDecimal getMaplesGrande(){
        return maplesGrande;
    }

    public void setMaplesGrande(BigDecimal maplesGrande){
        this.maplesGrande = maplesGrande;
    }

    public BigDecimal getMaplesMediano(){
        return maplesMediano;
    }

    public void setMaplesMediano(BigDecimal maplesMediano){
        this.maplesMediano = maplesMediano;
    }

    public BigDecimal getMaplesMedianito(){
        return maplesMedianito;
    }

    public void setMaplesMedianito(BigDecimal maplesMedianito){
        this.maplesMedianito = maplesMedianito;
    }

    public BigDecimal getMaplesPrepostura(){
        return maplesPrepostura;
    }

    public void setMaplesPrepostura(BigDecimal maplesPrepostura){
        this.maplesPrepostura = maplesPrepostura;
    }

    @Override
    public String toString() {
        return "Produccion{" +
                "fechaProduccion=" + fechaProduccion +
                ", nroLote=" + nroLote +
                ", cantidadMaples=" + cantidadMaples +
                ", cantidadHuevos=" + cantidadHuevos +
                ", maplesJumbo=" + maplesJumbo +
                ", maplesExtra=" + maplesExtra +
                ", maplesGrande=" + maplesGrande +
                ", maplesMediano=" + maplesMediano +
                ", maplesMedianito=" + maplesMedianito +
                ", maplesPrepostura=" + maplesPrepostura +
                '}';
    }
}
