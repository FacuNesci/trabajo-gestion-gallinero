package com.gallinero.model;

import java.time.LocalDate;

/**
 * Representa un lote de aves ponedoras dentro del sistema de gestión avícola.
 * <p>
 * Mapea directamente la entidad {@code gallinero.lote} de la base de datos,
 * manteniendo el registro de la población inicial, la fecha de nacimiento
 * (referencia para calcular semanas de vida y curva de postura), la raza del lote
 * y la cantidad de aves activas actualizada mediante triggers ante bajas.
 * </p>
 */
public class Lote {

    private int nroLote;
    private LocalDate fechaNacimiento;
    private int cantidadGallinasInicial;
    private int cantGallinasActual;
    private String raza;

    /**
     * Constructor por defecto requerido para la deserialización JSON (Gson)
     * e instanciación reflexiva.
     */
    public Lote(){
    }

    /**
     * Construye un lote con todos sus atributos definidos.
     *
     * @param nroLote                 Identificador único del lote.
     * @param fechaNacimiento         Fecha de nacimiento de las aves del lote.
     * @param cantidadGallinasInicial Cantidad total de aves al iniciar el lote (debe ser mayor a 0).
     * @param cantGallinasActual      Cantidad de aves vivas/activas actualmente en el lote.
     * @param raza                    Raza del lote (por ejemplo {@code RHODE_ISLAND_RED} o {@code LOHMANN_BROWN}).
     */
    public Lote(int nroLote, LocalDate fechaNacimiento, int cantidadGallinasInicial, int cantGallinasActual, String raza){
        this.nroLote = nroLote;
        this.fechaNacimiento = fechaNacimiento;
        this.cantidadGallinasInicial = cantidadGallinasInicial;
        this.cantGallinasActual = cantGallinasActual;
        this.raza = raza;
    }

    public int getNroLote(){
        return nroLote;
    }

    public void setNroLote(int nroLote){
        this.nroLote = nroLote;
    }

    public LocalDate getFechaNacimiento(){
        return fechaNacimiento;
    }

    public void setFechaNacimiento(LocalDate fechaNacimiento){
        this.fechaNacimiento = fechaNacimiento;
    }

    public int getCantidadGallinasInicial(){
        return cantidadGallinasInicial;
    }

    public void setCantidadGallinasInicial(int cantidadGallinasInicial){
        this.cantidadGallinasInicial = cantidadGallinasInicial;
    }

    public int getCantGallinasActual(){
        return cantGallinasActual;
    }

    public void setCantGallinasActual(int cantGallinasActual){
        this.cantGallinasActual = cantGallinasActual;
    }

    public String getRaza() {
        return raza;
    }

    public void setRaza(String raza) {
        this.raza = raza;
    }

    @Override
    public String toString(){
        return "Lote{" +
                "nroLote=" + nroLote +
                ", fechaNacimiento=" + fechaNacimiento +
                ", cantidadGallinasInicial=" + cantidadGallinasInicial +
                ", cantGallinasActual=" + cantGallinasActual +
                ", raza='" + raza + '\'' +
                '}';
    }
}