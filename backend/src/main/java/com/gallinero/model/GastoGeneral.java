package com.gallinero.model;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Representa un gasto operativo o general del establecimiento avícola
 * (como electricidad, mantenimiento, insumos veterinarios o fletes).
 * Corresponde a la entidad {@code gallinero.gasto_general} en la base de datos.
 */
public class GastoGeneral {

    private int idGasto;
    private LocalDate fechaGasto;
    private String descripcion;
    private BigDecimal monto;

    /**
     * Constructor por defecto sin argumentos.
     */
    public GastoGeneral() {
    }

    /**
     * Constructor completo para reconstruir un gasto general recuperado desde la base de datos.
     *
     * @param idGasto     Identificador único autogenerado del gasto.
     * @param fechaGasto  Fecha en la que se realizó o registró el gasto.
     * @param descripcion Detalle o concepto del gasto operativo.
     * @param monto       Importe monetario del gasto (debe ser mayor a cero).
     */
    public GastoGeneral(int idGasto, LocalDate fechaGasto, String descripcion, BigDecimal monto) {
        this.idGasto = idGasto;
        this.fechaGasto = fechaGasto;
        this.descripcion = descripcion;
        this.monto = monto;
    }

    /**
     * Constructor para instanciar un gasto general antes de ser persistido en la base de datos
     * (sin identificador autogenerado).
     *
     * @param fechaGasto  Fecha en la que se realizó o registró el gasto.
     * @param descripcion Detalle o concepto del gasto operativo.
     * @param monto       Importe monetario del gasto (debe ser mayor a cero).
     */
    public GastoGeneral(LocalDate fechaGasto, String descripcion, BigDecimal monto) {
        this.fechaGasto = fechaGasto;
        this.descripcion = descripcion;
        this.monto = monto;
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

    @Override
    public String toString() {
        return "GastoGeneral{" +
                "idGasto=" + idGasto +
                ", fechaGasto=" + fechaGasto +
                ", descripcion='" + descripcion + '\'' +
                ", monto=" + monto +
                '}';
    }
}