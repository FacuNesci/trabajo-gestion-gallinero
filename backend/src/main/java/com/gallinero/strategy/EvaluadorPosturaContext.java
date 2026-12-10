package com.gallinero.strategy;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * Contexto del patrón Strategy que delega el cálculo y evaluación de postura
 * a la estrategia configurada dinámicamente.
 */
public class EvaluadorPosturaContext {

    private CurvaPosturaStrategy strategy;

    public EvaluadorPosturaContext(CurvaPosturaStrategy strategy) {
        this.strategy = Objects.requireNonNull(strategy, "La estrategia no puede ser nula");
    }

    public void setStrategy(CurvaPosturaStrategy strategy) {
        this.strategy = Objects.requireNonNull(strategy, "La estrategia no puede ser nula");
    }

    public CurvaPosturaStrategy getStrategy() {
        return strategy;
    }

    public BigDecimal obtenerPorcentajeEsperado(int semanasVida) {
        return strategy.obtenerPorcentajeEsperado(semanasVida);
    }

    public int calcularHuevosEsperados(int cantidadGallinas, int semanasVida) {
        return strategy.calcularHuevosEsperados(cantidadGallinas, semanasVida);
    }

    public boolean esProduccionBaja(int huevosRecolectados, int cantidadGallinas, int semanasVida) {
        return strategy.esProduccionBaja(huevosRecolectados, cantidadGallinas, semanasVida);
    }
}