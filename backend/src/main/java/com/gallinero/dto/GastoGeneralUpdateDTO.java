package com.gallinero.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * DTO de entrada para la actualización parcial de un gasto general.
 */
public class GastoGeneralUpdateDTO {

    private LocalDate fechaGasto;
    private String descripcion;
    private BigDecimal monto;

    /**
     * Constructor por defecto requerido para la deserialización JSON (Gson).
     */
    public GastoGeneralUpdateDTO() {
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
