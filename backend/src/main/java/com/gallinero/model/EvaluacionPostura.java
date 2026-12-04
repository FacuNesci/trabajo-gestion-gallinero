package com.gallinero.model;

import java.util.Locale;

/**
 * Representa el resultado de evaluar la postura real de un lote contra la postura
 * ideal esperada para su edad en semanas.
 */
public class EvaluacionPostura {

    /**
     * Clasificación del estado productivo de un lote según la diferencia entre
     * la postura real observada y la postura ideal esperada.
     */
    public enum EstadoPostura {
        SIN_POSTURA_ESPERADA,
        OPTIMO,
        ALERTA,
        CRITICO
    }

    private final int nroLote;
    private final long semanasDeVida;
    private final double posturaReal;
    private final double posturaIdeal;
    private final double diferencia;
    private final EstadoPostura estado;

    /**
     * Construye una evaluación de postura con todos sus datos calculados.
     *
     * @param nroLote        Número del lote evaluado.
     * @param semanasDeVida  Semanas de vida cumplidas por el lote en la fecha evaluada.
     * @param posturaReal    Porcentaje de postura real observado.
     * @param posturaIdeal   Porcentaje de postura ideal esperado para la edad.
     * @param diferencia     Diferencia entre postura real e ideal (real - ideal).
     * @param estado         Clasificación resultante de la evaluación.
     */
    public EvaluacionPostura(int nroLote, long semanasDeVida, double posturaReal, double posturaIdeal,
                             double diferencia, EstadoPostura estado) {
        this.nroLote = nroLote;
        this.semanasDeVida = semanasDeVida;
        this.posturaReal = posturaReal;
        this.posturaIdeal = posturaIdeal;
        this.diferencia = diferencia;
        this.estado = estado;
    }

    public int getNroLote() {
        return nroLote;
    }

    public long getSemanasDeVida() {
        return semanasDeVida;
    }

    public double getPosturaReal() {
        return posturaReal;
    }

    public double getPosturaIdeal() {
        return posturaIdeal;
    }

    public double getDiferencia() {
        return diferencia;
    }

    public EstadoPostura getEstado() {
        return estado;
    }

    @Override
    public String toString() {
        return "EvaluacionPostura{" +
                "nroLote=" + nroLote +
                ", semanasDeVida=" + semanasDeVida +
                ", posturaReal=" + String.format(Locale.US, "%.2f", posturaReal) +
                "%, posturaIdeal=" + String.format(Locale.US, "%.2f", posturaIdeal) +
                "%, diferencia=" + String.format(Locale.US, "%.2f", diferencia) +
                "%, estado=" + estado +
                '}';
    }
}
