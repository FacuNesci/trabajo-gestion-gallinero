package com.gallinero.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * DTO de entrada para la actualización parcial de una compra de alimento.
 */
public class CompraAlimentoUpdateDTO {

    private LocalDate fechaCompra;
    private String tipoAlimento;
    private Integer cantidadBolsas;
    private BigDecimal precioPorBolsa;
    private String proveedor;

    /**
     * Constructor por defecto requerido para la deserialización JSON (Gson).
     */
    public CompraAlimentoUpdateDTO() {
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

    public Integer getCantidadBolsas() {
        return cantidadBolsas;
    }

    public void setCantidadBolsas(Integer cantidadBolsas) {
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
