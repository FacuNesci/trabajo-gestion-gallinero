package com.gallinero.dto;

import com.gallinero.model.Lote;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * DTO de salida que expone los datos de un {@link Lote} junto con su edad
 * actual en semanas.
 */
public class LoteResponseDTO {

    private int nroLote;
    private LocalDate fechaNacimiento;
    private int cantidadGallinasInicial;
    private int cantGallinasActual;
    private String raza;
    private long semanasDeVida;

    public LoteResponseDTO() {
    }

    public LoteResponseDTO(int nroLote, LocalDate fechaNacimiento, int cantidadGallinasInicial, int cantGallinasActual, String raza, long semanasDeVida) {
        this.nroLote = nroLote;
        this.fechaNacimiento = fechaNacimiento;
        this.cantidadGallinasInicial = cantidadGallinasInicial;
        this.cantGallinasActual = cantGallinasActual;
        this.raza = raza;
        this.semanasDeVida = semanasDeVida;
    }

    /**
     * Construye un {@link LoteResponseDTO} a partir de una entidad {@link Lote}.
     *
     * @param lote Entidad de dominio a convertir.
     * @return DTO listo para serializar a JSON.
     */
    public static LoteResponseDTO desdeEntidad(Lote lote) {
        long semanas = 0;
        if (lote.getFechaNacimiento() != null && !LocalDate.now().isBefore(lote.getFechaNacimiento())) {
            semanas = ChronoUnit.WEEKS.between(lote.getFechaNacimiento(), LocalDate.now());
        }
        return new LoteResponseDTO(
                lote.getNroLote(),
                lote.getFechaNacimiento(),
                lote.getCantidadGallinasInicial(),
                lote.getCantGallinasActual(),
                lote.getRaza(),
                semanas
        );
    }

    public int getNroLote() {
        return nroLote;
    }

    public void setNroLote(int nroLote) {
        this.nroLote = nroLote;
    }

    public LocalDate getFechaNacimiento() {
        return fechaNacimiento;
    }

    public void setFechaNacimiento(LocalDate fechaNacimiento) {
        this.fechaNacimiento = fechaNacimiento;
    }

    public int getCantidadGallinasInicial() {
        return cantidadGallinasInicial;
    }

    public void setCantidadGallinasInicial(int cantidadGallinasInicial) {
        this.cantidadGallinasInicial = cantidadGallinasInicial;
    }

    public int getCantGallinasActual() {
        return cantGallinasActual;
    }

    public void setCantGallinasActual(int cantGallinasActual) {
        this.cantGallinasActual = cantGallinasActual;
    }

    public String getRaza() {
        return raza;
    }

    public void setRaza(String raza) {
        this.raza = raza;
    }

    public long getSemanasDeVida() {
        return semanasDeVida;
    }

    public void setSemanasDeVida(long semanasDeVida) {
        this.semanasDeVida = semanasDeVida;
    }
}