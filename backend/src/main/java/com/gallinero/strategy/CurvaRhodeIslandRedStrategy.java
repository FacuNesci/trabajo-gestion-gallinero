package com.gallinero.strategy;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Estrategia concreta de curva de postura para la raza doble propósito
 * <b>Rhode Island Red</b>, más rústica y con madurez sexual ligeramente
 * más tardía que las líneas híbridas comerciales.
 */
public class CurvaRhodeIslandRedStrategy implements CurvaPosturaStrategy {

    private static final BigDecimal PORCENTAJE_RECRIA = new BigDecimal("0.00");
    private static final BigDecimal PORCENTAJE_INICIO = new BigDecimal("40.00");
    private static final BigDecimal PORCENTAJE_PICO = new BigDecimal("82.00");
    private static final BigDecimal PORCENTAJE_MEDIA = new BigDecimal("72.00");
    private static final BigDecimal PORCENTAJE_TARDIA = new BigDecimal("62.00");
    private static final BigDecimal PORCENTAJE_FINAL = new BigDecimal("50.00");
    private static final BigDecimal UMBRAL_MINIMO = new BigDecimal("0.90");

    @Override
    public BigDecimal obtenerPorcentajeEsperado(int semanasVida) {
        if (semanasVida < 0) {
            throw new IllegalArgumentException("Las semanas de vida no pueden ser negativas");
        }
        if (semanasVida <= 19) return PORCENTAJE_RECRIA;
        if (semanasVida <= 23) return PORCENTAJE_INICIO;
        if (semanasVida <= 45) return PORCENTAJE_PICO;
        if (semanasVida <= 65) return PORCENTAJE_MEDIA;
        if (semanasVida <= 80) return PORCENTAJE_TARDIA;
        return PORCENTAJE_FINAL;
    }

    @Override
    public int calcularHuevosEsperados(int cantidadGallinas, int semanasVida) {
        if (cantidadGallinas < 0) {
            throw new IllegalArgumentException("La cantidad de gallinas no puede ser negativa");
        }
        BigDecimal porcentaje = obtenerPorcentajeEsperado(semanasVida);
        return BigDecimal.valueOf(cantidadGallinas).multiply(porcentaje).divide(BigDecimal.valueOf(100), 0, RoundingMode.HALF_UP).intValue();
    }

    @Override
    public boolean esProduccionBaja(int huevosRecolectados, int cantidadGallinas, int semanasVida) {
        if (huevosRecolectados < 0) {
            throw new IllegalArgumentException("Los huevos recolectados no pueden ser negativos");
        }
        int huevosEsperados = calcularHuevosEsperados(cantidadGallinas, semanasVida);
        if (huevosEsperados == 0) {
            return false;
        }
        BigDecimal umbral = BigDecimal.valueOf(huevosEsperados).multiply(UMBRAL_MINIMO);
        return BigDecimal.valueOf(huevosRecolectados).compareTo(umbral) < 0;
    }
}