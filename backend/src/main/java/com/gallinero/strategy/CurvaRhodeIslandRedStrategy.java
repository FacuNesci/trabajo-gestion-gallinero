package com.gallinero.strategy;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Estrategia concreta de postura para la raza doble propósito
 * <b>Rhode Island Red</b>, que aplica la referencia fija de 92%.
 */
public class CurvaRhodeIslandRedStrategy implements CurvaPosturaStrategy {

    /**
     * Devuelve el porcentaje de postura ideal fijo de 92% para cualquier semana de vida.
     *
     * @param semanasVida Edad del lote en semanas (debe ser mayor o igual a 0).
     * @return Porcentaje de postura ideal fijo ({@code 92.00}).
     * @throws IllegalArgumentException Si {@code semanasVida} es menor que 0.
     */
    @Override
    public BigDecimal obtenerPorcentajeEsperado(int semanasVida) {
        if (semanasVida < 0) {
            throw new IllegalArgumentException("Las semanas de vida no pueden ser negativas");
        }
        return CurvaPosturaStrategy.POSTURA_IDEAL_FIJA;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public int calcularHuevosEsperados(int cantidadGallinas, int semanasVida) {
        if (cantidadGallinas < 0) {
            throw new IllegalArgumentException("La cantidad de gallinas no puede ser negativa");
        }
        BigDecimal porcentaje = obtenerPorcentajeEsperado(semanasVida);
        return BigDecimal.valueOf(cantidadGallinas).multiply(porcentaje).divide(BigDecimal.valueOf(100), 0, RoundingMode.HALF_UP).intValue();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean esProduccionBaja(int huevosRecolectados, int cantidadGallinas, int semanasVida) {
        if (huevosRecolectados < 0) {
            throw new IllegalArgumentException("Los huevos recolectados no pueden ser negativos");
        }
        if (cantidadGallinas < 0) {
            throw new IllegalArgumentException("La cantidad de gallinas no puede ser negativa");
        }
        BigDecimal posturaIdeal = obtenerPorcentajeEsperado(semanasVida);
        if (cantidadGallinas == 0 || posturaIdeal.compareTo(BigDecimal.ZERO) <= 0) {
            return false;
        }
        BigDecimal posturaReal = BigDecimal.valueOf(huevosRecolectados)
                .multiply(BigDecimal.valueOf(100))
                .divide(BigDecimal.valueOf(cantidadGallinas), 2, RoundingMode.HALF_UP);
        BigDecimal diferencia = posturaReal.subtract(posturaIdeal);
        return diferencia.compareTo(new BigDecimal("-5.00")) < 0;
    }
}
