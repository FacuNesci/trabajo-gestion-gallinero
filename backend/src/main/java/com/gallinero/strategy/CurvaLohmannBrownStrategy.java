package com.gallinero.strategy;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Estrategia concreta de curva de postura para la raza híbrida comercial
 * <b>Lohmann Brown</b>, caracterizada por su inicio temprano de postura
 * y un pico productivo elevado y sostenido.
 */
public class CurvaLohmannBrownStrategy implements CurvaPosturaStrategy {

    private static final BigDecimal PORCENTAJE_RECRIA = new BigDecimal("0.00");
    private static final BigDecimal PORCENTAJE_INICIO_18_19 = new BigDecimal("30.00");
    private static final BigDecimal PORCENTAJE_INICIO_20_21 = new BigDecimal("75.00");
    private static final BigDecimal PORCENTAJE_ASCENSO = new BigDecimal("92.00");
    private static final BigDecimal PORCENTAJE_PICO = new BigDecimal("95.00");
    private static final BigDecimal PORCENTAJE_POST_PICO = new BigDecimal("90.00");
    private static final BigDecimal PORCENTAJE_MEDIA = new BigDecimal("84.00");
    private static final BigDecimal PORCENTAJE_TARDIA = new BigDecimal("78.00");
    private static final BigDecimal PORCENTAJE_FINAL = new BigDecimal("70.00");

    /**
     * Calcula el porcentaje de postura diario esperado para un lote Lohmann Brown
     * según su semana de vida:
     * <ul>
     *   <li>Semanas &lt; 18 (cría/recría): {@code 0.00%}</li>
     *   <li>Semanas 18 a 19 (inicio de postura): {@code 30.00%}</li>
     *   <li>Semanas 20 a 21 (subida inicial): {@code 75.00%}</li>
     *   <li>Semanas 22 a 24 (ascenso): {@code 92.00%}</li>
     *   <li>Semanas 25 a 35 (pico de postura): {@code 95.00%}</li>
     *   <li>Semanas 36 a 50 (post-pico): {@code 90.00%}</li>
     *   <li>Semanas 51 a 65 (postura media): {@code 84.00%}</li>
     *   <li>Semanas 66 a 80 (postura tardía): {@code 78.00%}</li>
     *   <li>Semanas &gt; 80 (postura final): {@code 70.00%}</li>
     * </ul>
     *
     * @param semanasVida Edad del lote en semanas (debe ser mayor o igual a 0).
     * @return Porcentaje de postura esperado con dos decimales.
     * @throws IllegalArgumentException Si {@code semanasVida} es menor que 0.
     */
    @Override
    public BigDecimal obtenerPorcentajeEsperado(int semanasVida) {
        if (semanasVida < 0) {
            throw new IllegalArgumentException("Las semanas de vida deben ser mayores a cero");
        }
        if (semanasVida < 18) {
            return PORCENTAJE_RECRIA;
        } else if (semanasVida <= 19) {
            return PORCENTAJE_INICIO_18_19;
        } else if (semanasVida <= 21) {
            return PORCENTAJE_INICIO_20_21;
        } else if (semanasVida <= 24) {
            return PORCENTAJE_ASCENSO;
        } else if (semanasVida <= 35) {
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
            throw new IllegalArgumentException("La cantidad de gallinas debe ser positiva");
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
            throw new IllegalArgumentException("La cantidad de gallinas debe ser positiva");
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
