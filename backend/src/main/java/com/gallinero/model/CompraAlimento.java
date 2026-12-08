package com.gallinero.model;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Representa una compra de alimento balanceado o insumos nutricionales para el establecimiento avícola.
 * Corresponde a la entidad {@code gallinero.compra_alimento} en la base de datos.
 */
public class CompraAlimento {

    private int idCompra;
    private LocalDate fechaCompra;
    private String tipoAlimento;
    private int cantidadBolsas;
    private BigDecimal precioPorBolsa;
    private String proveedor;

    /**
     * Constructor por defecto sin argumentos.
     */
    public CompraAlimento() {
    }

    /**
     * Constructor completo para reconstruir una compra recuperada desde la base de datos.
     *
     * @param idCompra       Identificador único autogenerado de la compra.
     * @param fechaCompra    Fecha en la que se realizó la compra.
     * @param tipoAlimento   Tipo o denominación del alimento adquirido (ej. ponedora fase 1, recría).
     * @param cantidadBolsas Cantidad de bolsas adquiridas.
     * @param precioPorBolsa Precio unitario por bolsa en moneda local.
     * @param proveedor      Nombre del proveedor comercial, o {@code null} si no se especifica.
     */
    public CompraAlimento(int idCompra, LocalDate fechaCompra, String tipoAlimento,
                          int cantidadBolsas, BigDecimal precioPorBolsa, String proveedor) {
        this.idCompra = idCompra;
        this.fechaCompra = fechaCompra;
        this.tipoAlimento = tipoAlimento;
        this.cantidadBolsas = cantidadBolsas;
        this.precioPorBolsa = precioPorBolsa;
        this.proveedor = proveedor;
    }

    /**
     * Constructor para instanciar una compra antes de ser persistida en la base de datos
     * (sin identificador autogenerado).
     *
     * @param fechaCompra    Fecha en la que se realizó la compra.
     * @param tipoAlimento   Tipo o denominación del alimento adquirido.
     * @param cantidadBolsas Cantidad de bolsas adquiridas.
     * @param precioPorBolsa Precio unitario por bolsa en moneda local.
     * @param proveedor      Nombre del proveedor comercial, o {@code null} si no se especifica.
     */
    public CompraAlimento(LocalDate fechaCompra, String tipoAlimento,
                          int cantidadBolsas, BigDecimal precioPorBolsa, String proveedor) {
        this.fechaCompra = fechaCompra;
        this.tipoAlimento = tipoAlimento;
        this.cantidadBolsas = cantidadBolsas;
        this.precioPorBolsa = precioPorBolsa;
        this.proveedor = proveedor;
    }

    public int getIdCompra() {
        return idCompra;
    }

    public void setIdCompra(int idCompra) {
        this.idCompra = idCompra;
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

    /**
     * Calcula el importe total de la compra multiplicando el precio unitario por la cantidad de bolsas.
     *
     * @return El monto total de la compra, o {@link BigDecimal#ZERO} si {@code precioPorBolsa} es {@code null}.
     */
    public BigDecimal calcularPrecioTotal() {
        if (precioPorBolsa == null) {
            return BigDecimal.ZERO;
        }
        return precioPorBolsa.multiply(BigDecimal.valueOf(cantidadBolsas));
    }

    /**
     * Peso estándar en kilogramos de cada bolsa de alimento adquirida.
     */
    public static final int PESO_BOLSA_KG = 25;

    /**
     * Calcula el total de kilogramos adquiridos considerando bolsas estándar de 25 kg.
     *
     * @return Total de kilogramos de alimento de la compra.
     */
    public int calcularKilogramosTotales() {
        return cantidadBolsas * PESO_BOLSA_KG;
    }

    @Override
    public String toString() {
        return "CompraAlimento{" +
                "idCompra=" + idCompra +
                ", fechaCompra=" + fechaCompra +
                ", tipoAlimento='" + tipoAlimento + '\'' +
                ", cantidadBolsas=" + cantidadBolsas +
                ", precioPorBolsa=" + precioPorBolsa +
                ", proveedor='" + proveedor + '\'' +
                '}';
    }
}