package com.gallinero.model;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Representa un pedido o venta de maples de huevos a un cliente del establecimiento avícola.
 * Corresponde a la entidad {@code gallinero.pedido} en la base de datos, donde
 * {@code fechaPedido} indica la fecha pactada para la entrega del pedido.
 */
public class Pedido {

    public static final String ESTADO_PENDIENTE = "PENDIENTE";
    public static final String ESTADO_ENTREGADO = "ENTREGADO";
    public static final String ESTADO_VENDIDO = "VENDIDO";

    private int idPedido;
    private LocalDate fechaPedido;
    private BigDecimal cantidadMaples;
    private String tipoMaplePedido;
    private BigDecimal precioPorMaple;
    private String cliente;
    private String estado;

    /**
     * Constructor por defecto sin argumentos.
     */
    public Pedido() {
    }

    /**
     * Constructor completo para reconstruir un pedido recuperado desde la base de datos.
     *
     * @param idPedido        Identificador único autogenerado del pedido.
     * @param fechaPedido     Fecha pactada del pedido / entrega.
     * @param cantidadMaples  Cantidad de maples solicitados (debe ser mayor a cero).
     * @param tipoMaplePedido Clasificación del tamaño de maple ({@code prepostura}, {@code medianito},
     *                        {@code mediano}, {@code grande}, {@code extra} o {@code jumbo}).
     * @param precioPorMaple  Precio unitario por maple en moneda local.
     * @param cliente         Nombre del cliente comprador, o {@code null} si no se especifica.
     * @param estado          Estado del pedido: {@code PENDIENTE}, {@code ENTREGADO} o {@code VENDIDO}.
     */
    public Pedido(int idPedido, LocalDate fechaPedido, BigDecimal cantidadMaples, String tipoMaplePedido, BigDecimal precioPorMaple, String cliente, String estado) {
        this.idPedido = idPedido;
        this.fechaPedido = fechaPedido;
        this.cantidadMaples = cantidadMaples;
        this.tipoMaplePedido = tipoMaplePedido;
        this.precioPorMaple = precioPorMaple;
        this.cliente = cliente;
        this.estado = estado;
    }

    /**
     * Constructor para instanciar un pedido antes de ser persistido en la base de datos
     * (sin identificador autogenerado).
     *
     * @param fechaPedido     Fecha pactada del pedido / entrega.
     * @param cantidadMaples  Cantidad de maples solicitados (debe ser mayor a cero).
     * @param tipoMaplePedido Clasificación del tamaño de maple ({@code prepostura}, {@code medianito},
     *                        {@code mediano}, {@code grande}, {@code extra} o {@code jumbo}).
     * @param precioPorMaple  Precio unitario por maple en moneda local.
     * @param cliente         Nombre del cliente comprador, o {@code null} si no se especifica.
     * @param estado          Estado del pedido: {@code PENDIENTE}, {@code ENTREGADO} o {@code VENDIDO}.
     */
    public Pedido(LocalDate fechaPedido, BigDecimal cantidadMaples, String tipoMaplePedido, BigDecimal precioPorMaple, String cliente, String estado) {
        this.fechaPedido = fechaPedido;
        this.cantidadMaples = cantidadMaples;
        this.tipoMaplePedido = tipoMaplePedido;
        this.precioPorMaple = precioPorMaple;
        this.cliente = cliente;
        this.estado = estado;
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

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    /**
     * Calcula el importe total del pedido multiplicando la cantidad de maples por el precio unitario.
     *
     * @return El monto total del pedido, o {@link BigDecimal#ZERO} si alguno de los factores es {@code null}.
     */
    public BigDecimal calcularTotal() {
        if (cantidadMaples == null || precioPorMaple == null) {
            return BigDecimal.ZERO;
        }
        return cantidadMaples.multiply(precioPorMaple);
    }

    @Override
    public String toString() {
        return "Pedido{" +
                "idPedido=" + idPedido +
                ", fechaPedido=" + fechaPedido +
                ", cantidadMaples=" + cantidadMaples +
                ", tipoMaplePedido='" + tipoMaplePedido + '\'' +
                ", precioPorMaple=" + precioPorMaple +
                ", cliente='" + cliente + '\'' +
                ", estado='" + estado + '\'' +
                '}';
    }
}