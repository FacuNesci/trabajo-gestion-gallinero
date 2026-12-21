package com.gallinero.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * DTO de entrada para recibir los datos de una compra de alimento en formato JSON.
 */
public class CompraAlimentoRequestDTO {

    private LocalDate fechaCompra;
    private String tipoAlimento;
    private int cantidadBolsas;
    private BigDecimal precioPorBolsa;
    private String proveedor;

    /**
     * Constructor por defecto requerido para la deserialización JSON (Gson).
     */
    public CompraAlimentoRequestDTO() {
    }

    public LocalDate getFechaCompra() {
        return fechaCompra;
    }

    public void setFechaCompra(LocalDate fechaCompra) {
        this.fechaCompra = fechaCompra;
    }

    public String getTipoAlimento() {
        return tipoAlimento;
    }

    public void setTipoAlimento(String tipoAlimento) {
        this.tipoAlimento = tipoAlimento;
    }

    public int getCantidadBolsas() {
        return cantidadBolsas;
    }

    public void setCantidadBolsas(int cantidadBolsas) {
        this.cantidadBolsas = cantidadBolsas;
    }

    public BigDecimal getPrecioPorBolsa() {
        return precioPorBolsa;
    }

    public void setPrecioPorBolsa(BigDecimal precioPorBolsa) {
        this.precioPorBolsa = precioPorBolsa;
    }

    public String getProveedor() {
        return proveedor;
    }

    public void setProveedor(String proveedor) {
        this.proveedor = proveedor;
    }
}
