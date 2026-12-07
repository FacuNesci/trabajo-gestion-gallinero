package com.gallinero.model;

import java.time.LocalDate;

/**
 * Representa un registro de baja o mortalidad de aves ocurrido en un lote del establecimiento avícola.
 * Corresponde a la entidad {@code gallinero.baja_gallina} en la base de datos.
 */
public class BajaGallina {
    private int idBaja;
    private int nroLote;
    private LocalDate fechaBaja;
    private int cantidadBajas;
    private String motivo;

    /**
     * Constructor por defecto sin argumentos.
     */
    public BajaGallina() {
    }

    /**
     * Constructor para instanciar un registro de baja antes de ser persistido en la base de datos
     * (sin identificador autogenerado).
     *
     * @param nroLote       Número identificador del lote afectado.
     * @param fechaBaja     Fecha en la que se registró la baja.
     * @param cantidadBajas Cantidad de aves dadas de baja (debe ser mayor a cero).
     * @param motivo        Causa o descripción de la baja, o {@code null} si no se especifica.
     */
    public BajaGallina(int nroLote, LocalDate fechaBaja, int cantidadBajas, String motivo) {
        this.nroLote = nroLote;
        this.fechaBaja = fechaBaja;
        this.cantidadBajas = cantidadBajas;
        this.motivo = motivo;
    }

    /**
     * Constructor completo para reconstruir un registro de baja recuperado desde la base de datos.
     *
     * @param idBaja        Identificador único autogenerado del registro de baja.
     * @param nroLote       Número identificador del lote afectado.
     * @param fechaBaja     Fecha en la que se registró la baja.
     * @param cantidadBajas Cantidad de aves dadas de baja.
     * @param motivo        Causa o descripción de la baja, o {@code null} si no se especifica.
     */
    public BajaGallina(int idBaja, int nroLote, LocalDate fechaBaja, int cantidadBajas, String motivo) {
        this.idBaja = idBaja;
        this.nroLote = nroLote;
        this.fechaBaja = fechaBaja;
        this.cantidadBajas = cantidadBajas;
        this.motivo = motivo;
    }

    public int getIdBaja() {
        return idBaja;
    }

    public void setIdBaja(int idBaja) {
        this.idBaja = idBaja;
    }

    public int getNroLote() {
        return nroLote;
    }

    public void setNroLote(int nroLote) {
        this.nroLote = nroLote;
    }

    public LocalDate getFechaBaja() {
        return fechaBaja;
    }

    public void setFechaBaja(LocalDate fechaBaja) {
        this.fechaBaja = fechaBaja;
    }

    public int getCantidadBajas() {
        return cantidadBajas;
    }

    public void setCantidadBajas(int cantidadBajas) {
        this.cantidadBajas = cantidadBajas;
    }

    public String getMotivo() {
        return motivo;
    }
    
    public void setMotivo(String motivo) {
        this.motivo = motivo;
    }

    @Override
    public String toString() {
        return "BajaGallina{" +
                "idBaja=" + idBaja +
                ", nroLote=" + nroLote +
                ", fechaBaja=" + fechaBaja +
                ", cantidadBajas=" + cantidadBajas +
                ", motivo=" + motivo +
                '}';
    }
}