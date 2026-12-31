package com.gallinero.strategy;

import java.math.BigDecimal;

/**
 * Estrategia para calcular y evaluar el rendimiento esperado de postura
 * de un lote de gallinas ponedoras contra la referencia fija de 92%.
 */
public interface CurvaPosturaStrategy {

    /**
     * Porcentaje de postura ideal de referencia, fijo para todas las semanas y razas.
     */
    BigDecimal POSTURA_IDEAL_FIJA = new BigDecimal("92.00");

    /**
     * Obtiene el porcentaje de postura ideal de referencia (92.00%)
     * para una semana de vida determinada del lote.
     *
     * @param semanasVida Edad del lote en semanas (debe ser mayor o igual a 0).
     * @return Porcentaje de postura ideal fijo ({@code 92.00}).
     * @throws IllegalArgumentException Si {@code semanasVida} es negativo.
     */
    BigDecimal obtenerPorcentajeEsperado(int semanasVida);

    /**
     * Calcula la cantidad entera de huevos diarios esperados para una población
     * y edad de lote determinadas.
     *
     * @param cantidadGallinas Cantidad de aves activas en el lote (debe ser mayor o igual a 0).
     * @param semanasVida      Edad del lote en semanas (debe ser mayor o igual a 0).
     * @return Cantidad esperada de huevos en el día.
     * @throws IllegalArgumentException Si alguno de los parámetros es negativo.
     */
    int calcularHuevosEsperados(int cantidadGallinas, int semanasVida);

    /**
     * Evalúa si la producción diaria registrada presenta una caída anormal respecto
     * a la postura ideal fija de 92%.
     *
     * <p>Se considera baja cuando la postura real queda más de 5 puntos porcentuales
     * por debajo de la postura ideal (estado ALERTA o CRITICO).</p>
     *
     * @param huevosRecolectados Cantidad real de huevos recolectados en la jornada.
     * @param cantidadGallinas   Cantidad de aves activas en el lote.
     * @param semanasVida        Edad del lote en semanas.
     * @return {@code true} si la producción real está por debajo del umbral aceptable;
     *         {@code false} si cumple o si no hay postura esperada.
     * @throws IllegalArgumentException Si alguno de los parámetros es negativo.
     */
    boolean esProduccionBaja(int huevosRecolectados, int cantidadGallinas, int semanasVida);
}