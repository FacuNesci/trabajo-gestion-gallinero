package com.gallinero.strategy;

import com.gallinero.model.EvaluacionPostura;
import java.math.BigDecimal;
import java.util.Objects;

/**
 * Contexto del patrón Strategy que delega el cálculo y evaluación de postura
 * a la estrategia configurada dinámicamente.
 */
public class EvaluadorPosturaContext {

    private CurvaPosturaStrategy strategy;

    /**
     * Crea el contexto con una estrategia inicial.
     *
     * @param strategy Estrategia de curva de postura a utilizar.
     */
    public EvaluadorPosturaContext(CurvaPosturaStrategy strategy) {
        this.strategy = Objects.requireNonNull(strategy, "La estrategia no puede ser nula");
    }

    /**
     * Cambia la estrategia utilizada por el contexto.
     *
     * @param strategy Nueva estrategia de curva de postura.
     */
    public void setStrategy(CurvaPosturaStrategy strategy) {
        this.strategy = Objects.requireNonNull(strategy, "La estrategia no puede ser nula");
    }

    /**
     * Devuelve la estrategia actualmente configurada.
     *
     * @return Estrategia de curva de postura.
     */
    public CurvaPosturaStrategy getStrategy() {
        return strategy;
    }

    /**
     * Obtiene el porcentaje de postura esperado según la estrategia configurada.
     *
     * @param semanasVida Edad del lote en semanas.
     * @return Porcentaje esperado.
     */
    public BigDecimal obtenerPorcentajeEsperado(int semanasVida) {
        return strategy.obtenerPorcentajeEsperado(semanasVida);
    }

    /**
     * Calcula los huevos esperados según la estrategia configurada.
     *
     * @param cantidadGallinas Cantidad de aves activas.
     * @param semanasVida      Edad del lote en semanas.
     * @return Huevos esperados.
     */
    public int calcularHuevosEsperados(int cantidadGallinas, int semanasVida) {
        return strategy.calcularHuevosEsperados(cantidadGallinas, semanasVida);
    }

    /**
     * Determina si la producción está por debajo del umbral aceptable.
     *
     * @param huevosRecolectados Huevos recolectados reales.
     * @param cantidadGallinas   Cantidad de aves activas.
     * @param semanasVida        Edad del lote en semanas.
     * @return {@code true} si la producción es baja.
     */
    public boolean esProduccionBaja(int huevosRecolectados, int cantidadGallinas, int semanasVida) {
        return strategy.esProduccionBaja(huevosRecolectados, cantidadGallinas, semanasVida);
    }

    /**
     * Evalúa la producción diaria y clasifica su estado usando la estrategia configurada.
     *
     * @param nroLote            Número de lote.
     * @param semanasVida        Edad del lote en semanas.
     * @param huevosRecolectados Huevos recolectados en el día.
     * @param cantidadGallinas   Cantidad de aves activas.
     * @return Evaluación de postura diaria.
     */
    public EvaluacionPostura evaluarProduccionDiaria(int nroLote, int semanasVida, int huevosRecolectados, int cantidadGallinas) {
        if (huevosRecolectados < 0) {
            throw new IllegalArgumentException("Los huevos recolectados no pueden ser negativos");
        }
        if (cantidadGallinas <= 0) {
            throw new IllegalArgumentException("La cantidad de gallinas debe ser mayor a 0");
        }

        BigDecimal posturaReal = BigDecimal.valueOf(huevosRecolectados)
                .multiply(BigDecimal.valueOf(100))
                .divide(BigDecimal.valueOf(cantidadGallinas), 2, java.math.RoundingMode.HALF_UP);
        return evaluarPorcentaje(nroLote, semanasVida, posturaReal.doubleValue());
    }

    /**
     * Evalúa un porcentaje real de postura contra el ideal de la estrategia configurada.
     *
     * @param nroLote     Número de lote.
     * @param semanasVida Edad del lote en semanas.
     * @param posturaReal Porcentaje real de postura.
     * @return Evaluación de postura con estado clasificado.
     */
    public EvaluacionPostura evaluarPorcentaje(int nroLote, int semanasVida, double posturaReal) {
        BigDecimal posturaIdeal = obtenerPorcentajeEsperado(semanasVida);
        BigDecimal diferencia = BigDecimal.valueOf(posturaReal).subtract(posturaIdeal);

        EvaluacionPostura.EstadoPostura estado;
        if (posturaIdeal.compareTo(BigDecimal.ZERO) <= 0) {
            estado = EvaluacionPostura.EstadoPostura.SIN_POSTURA_ESPERADA;
        } else if (diferencia.compareTo(new BigDecimal("-5.00")) >= 0) {
            estado = EvaluacionPostura.EstadoPostura.OPTIMO;
        } else if (diferencia.compareTo(new BigDecimal("-12.00")) >= 0) {
            estado = EvaluacionPostura.EstadoPostura.ALERTA;
        } else {
            estado = EvaluacionPostura.EstadoPostura.CRITICO;
        }

        return new EvaluacionPostura(
                nroLote,
                semanasVida,
                posturaReal,
                posturaIdeal.doubleValue(),
                diferencia.doubleValue(),
                estado
        );
    }
}