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
    private static final BigDecimal PORCENTAJE_INICIO = new BigDecimal("35.00");
    private static final BigDecimal PORCENTAJE_ASCENSO = new BigDecimal("65.00");
    private static final BigDecimal PORCENTAJE_PICO = new BigDecimal("80.00");
    private static final BigDecimal PORCENTAJE_POST_PICO = new BigDecimal("75.00");
    private static final BigDecimal PORCENTAJE_MEDIA = new BigDecimal("70.00");
    private static final BigDecimal PORCENTAJE_TARDIA = new BigDecimal("65.00");
    private static final BigDecimal PORCENTAJE_FINAL = new BigDecimal("60.00");

    /**
     * Calcula el porcentaje de postura diario esperado para un lote Rhode Island Red
     * según su semana de vida:
     * <ul>
     *   <li>Semanas &lt; 20 (cría/recría): {@code 0.00%}</li>
     *   <li>Semanas 20 a 22 (inicio de postura): {@code 35.00%}</li>
     *   <li>Semanas 23 a 25 (ascenso): {@code 65.00%}</li>
     *   <li>Semanas 26 a 36 (pico de postura): {@code 80.00%}</li>
     *   <li>Semanas 37 a 50 (post-pico): {@code 75.00%}</li>
     *   <li>Semanas 51 a 65 (postura media): {@code 70.00%}</li>
     *   <li>Semanas 66 a 80 (postura tardía): {@code 65.00%}</li>
     *   <li>Semanas &gt; 80 (postura final): {@code 60.00%}</li>
     * </ul>
     *
     * @param semanasVida Edad del lote en semanas (debe ser mayor o igual a 0).
     * @return Porcentaje de postura esperado con dos decimales.
     * @throws IllegalArgumentException Si {@code semanasVida} es menor que 0.
     */
    @Override
    public BigDecimal obtenerPorcentajeEsperado(int semanasVida) {
        if (semanasVida < 0) {
            throw new IllegalArgumentException("Las semanas de vida no pueden ser negativas");
        }
        if (semanasVida < 20) {
            return PORCENTAJE_RECRIA;
        } else if (semanasVida <= 22) {
            return PORCENTAJE_INICIO;
        } else if (semanasVida <= 25) {
            return PORCENTAJE_ASCENSO;
        } else if (semanasVida <= 36) {
            return PORCENTAJE_PICO;
        } else if (semanasVida <= 50) {
            return PORCENTAJE_POST_PICO;
        } else if (semanasVida <= 65) {
            return PORCENTAJE_MEDIA;
        } else if (semanasVida <= 80) {
            return PORCENTAJE_TARDIA;
        } else {
            return PORCENTAJE_FINAL;
        }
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
