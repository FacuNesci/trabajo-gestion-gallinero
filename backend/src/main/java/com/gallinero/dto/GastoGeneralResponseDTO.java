package com.gallinero.dto;

import com.gallinero.model.GastoGeneral;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * DTO de salida para serializar un registro de gasto general en formato JSON.
 */
public class GastoGeneralResponseDTO {

    private int idGasto;
    private LocalDate fechaGasto;
    private String descripcion;
    private BigDecimal monto;

    /**
     * Constructor por defecto.
     */
    public GastoGeneralResponseDTO() {
    }

    /**
     * Construye un DTO de respuesta a partir de una entidad {@link GastoGeneral}.
     *
     * @param gasto Entidad de dominio a convertir.
     * @return Instancia de {@link GastoGeneralResponseDTO} con los datos mapeados,
     *         o {@code null} si la entidad recibida es nula.
     */
    public static GastoGeneralResponseDTO desdeEntidad(GastoGeneral gasto) {
        if (gasto == null) {
            return null;
        }
        GastoGeneralResponseDTO dto = new GastoGeneralResponseDTO();
        dto.setIdGasto(gasto.getIdGasto());
        dto.setFechaGasto(gasto.getFechaGasto());
        dto.setDescripcion(gasto.getDescripcion());
        dto.setMonto(gasto.getMonto());
        return dto;
    }

    public int getIdGasto() {
        return idGasto;
    }

    public void setIdGasto(int idGasto) {
        this.idGasto = idGasto;
    }

    public LocalDate getFechaGasto() {
        return fechaGasto;
    }

    public void setFechaGasto(LocalDate fechaGasto) {
        this.fechaGasto = fechaGasto;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public BigDecimal getMonto() {
        return monto;
    }

    public void setMonto(BigDecimal monto) {
        this.monto = monto;
    }
}
