package com.gallinero.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * DTO de entrada para la actualización parcial de un pedido.
 */
public class PedidoUpdateDTO {

    private LocalDate fechaPedido;
    private BigDecimal cantidadMaples;
    private String tipoMaplePedido;
    private BigDecimal precioPorMaple;
    private String cliente;
    private Boolean vendido;

    /**
     * Constructor por defecto requerido para la deserialización JSON (Gson).
     */
    public PedidoUpdateDTO() {
    }

    public LocalDate getFechaPedido() {
        return fechaPedido;
    }

    public void setFechaPedido(LocalDate fechaPedido) {
        this.fechaPedido = fechaPedido;
    }

    public BigDecimal getCantidadMaples() {
        return cantidadMaples;
    }

    public void setCantidadMaples(BigDecimal cantidadMaples) {
        this.cantidadMaples = cantidadMaples;
    }

    public String getTipoMaplePedido() {
        return tipoMaplePedido;
    }

    public void setTipoMaplePedido(String tipoMaplePedido) {
        this.tipoMaplePedido = tipoMaplePedido;
    }

    public BigDecimal getPrecioPorMaple() {
        return precioPorMaple;
    }

    public void setPrecioPorMaple(BigDecimal precioPorMaple) {
        this.precioPorMaple = precioPorMaple;
    }

    public String getCliente() {
        return cliente;
    }

    public void setCliente(String cliente) {
        this.cliente = cliente;
    }

    public Boolean getVendido() {
        return vendido;
    }

    public void setVendido(Boolean vendido) {
        this.vendido = vendido;
    }
}
