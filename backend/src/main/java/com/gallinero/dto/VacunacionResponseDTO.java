package com.gallinero.dto;

import com.gallinero.model.Vacunacion;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * DTO de salida para serializar un registro de vacunación en formato JSON.
 */
public class VacunacionResponseDTO {

    private int idVacunacion;
    private int nroLote;
    private LocalDate fechaVacunacion;
    private String tipoVacuna;
    private String dosisOVia;
    private LocalDate proximaFecha;
    private String observaciones;
    private BigDecimal monto;

    /**
     * Constructor por defecto.
     */
    public VacunacionResponseDTO() {
    }

    /**
     * Construye un DTO de respuesta a partir de una entidad {@link Vacunacion}.
     *
     * @param vacunacion Entidad de dominio a convertir.
     * @return Instancia de {@link VacunacionResponseDTO} con los datos mapeados,
     *         o {@code null} si la entidad recibida es nula.
     */
    public static VacunacionResponseDTO desdeEntidad(Vacunacion vacunacion) {
        if (vacunacion == null) {
            return null;
        }
        VacunacionResponseDTO dto = new VacunacionResponseDTO();
        dto.setIdVacunacion(vacunacion.getIdVacunacion());
        dto.setNroLote(vacunacion.getNroLote());
        dto.setFechaVacunacion(vacunacion.getFechaVacunacion());
        dto.setTipoVacuna(vacunacion.getTipoVacuna());
        dto.setDosisOVia(vacunacion.getDosisOVia());
        dto.setProximaFecha(vacunacion.getProximaFecha());
        dto.setObservaciones(vacunacion.getObservaciones());
        BigDecimal monto = vacunacion.getMonto();
        if (monto == null) {
            monto = BigDecimal.ZERO;
        }
        dto.setMonto(monto);
        return dto;
    }

    public int getIdVacunacion() {
        return idVacunacion;
    }

    public void setIdVacunacion(int idVacunacion) {
        this.idVacunacion = idVacunacion;
    }

    public int getNroLote() {
        return nroLote;
    }

    public void setNroLote(int nroLote) {
        this.nroLote = nroLote;
    }

    public LocalDate getFechaVacunacion() {
        return fechaVacunacion;
    }

    public void setFechaVacunacion(LocalDate fechaVacunacion) {
        this.fechaVacunacion = fechaVacunacion;
    }

    public String getTipoVacuna() {
        return tipoVacuna;
    }

    public void setTipoVacuna(String tipoVacuna) {
        this.tipoVacuna = tipoVacuna;
    }

    public String getDosisOVia() {
        return dosisOVia;
    }

    public void setDosisOVia(String dosisOVia) {
        this.dosisOVia = dosisOVia;
    }

    public LocalDate getProximaFecha() {
        return proximaFecha;
    }

    public void setProximaFecha(LocalDate proximaFecha) {
        this.proximaFecha = proximaFecha;
    }

    public String getObservaciones() {
        return observaciones;
    }

    public void setObservaciones(String observaciones) {
        this.observaciones = observaciones;
    }

    public BigDecimal getMonto() {
        return monto;
    }

    public void setMonto(BigDecimal monto) {
        this.monto = monto;
    }
}