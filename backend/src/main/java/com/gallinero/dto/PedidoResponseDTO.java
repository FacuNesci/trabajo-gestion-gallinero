package com.gallinero.dto;

import com.gallinero.model.Pedido;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * DTO de salida para serializar un registro de pedido en formato JSON.
 */
public class PedidoResponseDTO {

    private int idPedido;
    private LocalDate fechaPedido;
    private BigDecimal cantidadMaples;
    private String tipoMaplePedido;
    private BigDecimal precioPorMaple;
    private String cliente;
    private boolean vendido;

    /**
     * Constructor por defecto.
     */
    public PedidoResponseDTO() {
    }

    /**
     * Construye un DTO de respuesta a partir de una entidad {@link Pedido}.
     *
     * @param pedido Entidad de dominio a convertir.
     * @return Instancia de {@link PedidoResponseDTO} con los datos mapeados,
     *         o {@code null} si la entidad recibida es nula.
     */
    public static PedidoResponseDTO desdeEntidad(Pedido pedido) {
        if (pedido == null) {
            return null;
        }
        PedidoResponseDTO dto = new PedidoResponseDTO();
        dto.setIdPedido(pedido.getIdPedido());
        dto.setFechaPedido(pedido.getFechaPedido());
        dto.setCantidadMaples(pedido.getCantidadMaples());
        dto.setTipoMaplePedido(pedido.getTipoMaplePedido());
        dto.setPrecioPorMaple(pedido.getPrecioPorMaple());
        dto.setCliente(pedido.getCliente());
        dto.setVendido(pedido.isVendido());
        return dto;
    }

    public int getIdPedido() {
        return idPedido;
    }

    public void setIdPedido(int idPedido) {
        this.idPedido = idPedido;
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
