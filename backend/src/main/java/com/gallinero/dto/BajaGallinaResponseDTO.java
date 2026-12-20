package com.gallinero.dto;

import com.gallinero.model.BajaGallina;

import java.time.LocalDate;

/**
 * DTO de salida para serializar un registro de baja de gallinas en formato JSON.
 */
public class BajaGallinaResponseDTO {

    private int idBaja;
    private int nroLote;
    private LocalDate fechaBaja;
    private int cantidadBajas;
    private String motivo;

    /**
     * Constructor por defecto.
     */
    public BajaGallinaResponseDTO() {
    }

    /**
     * Construye un DTO de respuesta a partir de una entidad {@link BajaGallina}.
     *
     * @param baja Entidad de dominio a convertir.
     * @return Instancia de {@link BajaGallinaResponseDTO} con los datos mapeados,
     *         o {@code null} si la entidad recibida es nula.
     */
    public static BajaGallinaResponseDTO desdeEntidad(BajaGallina baja) {
        if (baja == null) {
            return null;
        }
        BajaGallinaResponseDTO dto = new BajaGallinaResponseDTO();
        dto.setIdBaja(baja.getIdBaja());
        dto.setNroLote(baja.getNroLote());
        dto.setFechaBaja(baja.getFechaBaja());
        dto.setCantidadBajas(baja.getCantidadBajas());
        dto.setMotivo(baja.getMotivo());
        return dto;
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
}