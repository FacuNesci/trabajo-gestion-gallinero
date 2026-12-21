package com.gallinero.dto;

import java.math.BigDecimal;

/**
 * DTO de salida para una fila de la vista de ventas por tipo de maple.
 */
public class VentasPorTipoMapleDTO {

    private String tipoMaplePedido;
    private Integer cantidadPedidos;
    private BigDecimal totalMaples;
    private BigDecimal ingresoTotal;

    /**
     * Constructor por defecto.
     */
    public VentasPorTipoMapleDTO() {
    }

    /**
     * Construye un DTO con los valores de una fila de la vista.
     *
     * @param tipoMaplePedido Tipo de maple vendido.
     * @param cantidadPedidos Cantidad de pedidos del tipo de maple.
     * @param totalMaples     Total de maples vendidos del tipo.
     * @param ingresoTotal    Ingreso total generado por el tipo de maple.
     */
    public VentasPorTipoMapleDTO(String tipoMaplePedido, Integer cantidadPedidos,
                                 BigDecimal totalMaples, BigDecimal ingresoTotal) {
        this.tipoMaplePedido = tipoMaplePedido;
        this.cantidadPedidos = cantidadPedidos;
        this.totalMaples = totalMaples;
        this.ingresoTotal = ingresoTotal;
    }

    public String getTipoMaplePedido() {
        return tipoMaplePedido;
    }

    public void setTipoMaplePedido(String tipoMaplePedido) {
        this.tipoMaplePedido = tipoMaplePedido;
    }

    public Integer getCantidadPedidos() {
        return cantidadPedidos;
    }

    public void setCantidadPedidos(Integer cantidadPedidos) {
        this.cantidadPedidos = cantidadPedidos;
    }

    public BigDecimal getTotalMaples() {
        return totalMaples;
    }

    public void setTotalMaples(BigDecimal totalMaples) {
        this.totalMaples = totalMaples;
    }

    public BigDecimal getIngresoTotal() {
        return ingresoTotal;
    }

    public void setIngresoTotal(BigDecimal ingresoTotal) {
        this.ingresoTotal = ingresoTotal;
    }
}
