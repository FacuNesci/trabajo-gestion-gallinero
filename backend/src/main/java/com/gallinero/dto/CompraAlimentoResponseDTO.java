package com.gallinero.dto;

import com.gallinero.model.CompraAlimento;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * DTO de salida para serializar un registro de compra de alimento en formato JSON.
 */
public class CompraAlimentoResponseDTO {

    private int idCompra;
    private LocalDate fechaCompra;
    private String tipoAlimento;
    private int cantidadBolsas;
    private BigDecimal precioPorBolsa;
    private String proveedor;

    /**
     * Constructor por defecto.
     */
    public CompraAlimentoResponseDTO() {
    }

    /**
     * Construye un DTO de respuesta a partir de una entidad {@link CompraAlimento}.
     *
     * @param compra Entidad de dominio a convertir.
     * @return Instancia de {@link CompraAlimentoResponseDTO} con los datos mapeados,
     *         o {@code null} si la entidad recibida es nula.
     */
    public static CompraAlimentoResponseDTO desdeEntidad(CompraAlimento compra) {
        if (compra == null) {
            return null;
        }
        CompraAlimentoResponseDTO dto = new CompraAlimentoResponseDTO();
        dto.setIdCompra(compra.getIdCompra());
        dto.setFechaCompra(compra.getFechaCompra());
        dto.setTipoAlimento(compra.getTipoAlimento());
        dto.setCantidadBolsas(compra.getCantidadBolsas());
        dto.setPrecioPorBolsa(compra.getPrecioPorBolsa());
        dto.setProveedor(compra.getProveedor());
        return dto;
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
}
