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
    private static final BigDecimal PORCENTAJE_INICIO = new BigDecimal("45.00");
    private static final BigDecimal PORCENTAJE_PICO = new BigDecimal("93.00");
    private static final BigDecimal PORCENTAJE_MEDIA = new BigDecimal("85.00");
    private static final BigDecimal PORCENTAJE_TARDIA = new BigDecimal("75.00");
    private static final BigDecimal PORCENTAJE_FINAL = new BigDecimal("60.00");
    private static final BigDecimal UMBRAL_MINIMO = new BigDecimal("0.90");

    /**
     * Calcula el porcentaje de postura diario esperado para un lote Lohmann Brown
     * según su semana de vida:
     * <ul>
     *   <li>Semanas 0 a 17 (cría/recría): {@code 0.00%}</li>
     *   <li>Semanas 18 a 21 (inicio de postura): {@code 45.00%}</li>
     *   <li>Semanas 22 a 45 (pico de postura): {@code 93.00%}</li>
     *   <li>Semanas 46 a 65 (postura media): {@code 85.00%}</li>
     *   <li>Semanas 66 a 80 (postura tardía): {@code 75.00%}</li>
     *   <li>Más de 80 semanas: {@code 60.00%}</li>
     * </ul>
     *
     * @param semanasVida Edad del lote en semanas (debe ser mayor o igual a 0).
     * @return Porcentaje de postura esperado con dos decimales.
     * @throws IllegalArgumentException Si {@code semanasVida} es menor que 0.
     */
    @Override
    public BigDecimal obtenerPorcentajeEsperado(int semanasVida) {
        if(semanasVida < 0){
            throw new IllegalArgumentException("Las semanas de vida deben ser mayores a cero");
        }
        if(semanasVida <= 17) return PORCENTAJE_RECRIA;
        if(semanasVida >= 18 && semanasVida <= 21) return PORCENTAJE_INICIO;
        if(semanasVida >= 22 && semanasVida <= 45) return PORCENTAJE_PICO;
        if(semanasVida >= 46 && semanasVida <= 65) return PORCENTAJE_MEDIA; 
        if(semanasVida >= 66 && semanasVida <= 80) return PORCENTAJE_TARDIA;
        return PORCENTAJE_FINAL;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public int calcularHuevosEsperados(int cantidadGallinas, int semanasVida) {
        if(cantidadGallinas < 0){
            throw new IllegalArgumentException("La cantidad de gallinas debe ser positiva");
        }
        BigDecimal porcentaje = obtenerPorcentajeEsperado(semanasVida);
        return BigDecimal.valueOf(cantidadGallinas).multiply(porcentaje).divide(BigDecimal.valueOf(100),0,RoundingMode.HALF_UP).intValue(); 
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean esProduccionBaja(int huevosRecolectados, int cantidadGallinas, int semanasVida) {
        if(huevosRecolectados < 0){
            throw new IllegalArgumentException("Los huevos recolectados no pueden ser negativos");
        }
        int huevosEsperados = calcularHuevosEsperados(cantidadGallinas, semanasVida);
        if(huevosEsperados == 0) return false;

        BigDecimal umbral = BigDecimal.valueOf(huevosEsperados).multiply(UMBRAL_MINIMO);
        return BigDecimal.valueOf(huevosRecolectados).compareTo(umbral) < 0;
    }
}