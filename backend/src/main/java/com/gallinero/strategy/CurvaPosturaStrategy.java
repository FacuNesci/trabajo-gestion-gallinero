package com.gallinero.strategy;

import java.math.BigDecimal;

/**
 * Estrategia para calcular y evaluar el rendimiento esperado de postura
 * según la genética o raza de un lote de gallinas ponedoras.
 */
public interface CurvaPosturaStrategy {

    /**
     * Obtiene el porcentaje de postura diario esperado (de 0.00 a 100.00)
     * para una semana de vida determinada del lote.
     *
     * @param semanasVida Edad del lote en semanas (debe ser mayor o igual a 0).
     * @return Porcentaje de postura esperado (ej. {@code new BigDecimal("93.00")}).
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
     * a lo esperado por la curva de la raza (umbral: por debajo del 90% de lo esperado).
     *
     * @param huevosRecolectados Cantidad real de huevos recolectados en la jornada.
     * @param cantidadGallinas   Cantidad de aves activas en el lote.
     * @param semanasVida        Edad del lote en semanas.
     * @return {@code true} si la producción real está por debajo del umbral aceptable;
     *         {@code false} si cumple o si el esperado es cero.
     * @throws IllegalArgumentException Si alguno de los parámetros es negativo.
     */
    boolean esProduccionBaja(int huevosRecolectados, int cantidadGallinas, int semanasVida);
}