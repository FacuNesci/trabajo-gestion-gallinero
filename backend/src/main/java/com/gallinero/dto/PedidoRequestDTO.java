package com.gallinero.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * DTO de entrada para recibir los datos de un pedido en formato JSON.
 */
public class PedidoRequestDTO {

    private LocalDate fechaPedido;
    private BigDecimal cantidadMaples;
    private String tipoMaplePedido;
    private BigDecimal precioPorMaple;
    private String cliente;
    private boolean vendido;

    /**
     * Constructor por defecto requerido para la deserialización JSON (Gson).
     */
    public PedidoRequestDTO() {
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

    public boolean isVendido() {
        return vendido;
    }

    public void setVendido(boolean vendido) {
        this.vendido = vendido;
    }
}
