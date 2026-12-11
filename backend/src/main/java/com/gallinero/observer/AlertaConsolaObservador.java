package com.gallinero.observer;

import java.util.Objects;

import com.gallinero.model.EvaluacionPostura;

/**
 * Observador concreto que consulta el estado del {@link Observable} mediante modelo Pull
 * e imprime una alerta formateada por salida estándar cuando detecta una caída de postura.
 */
public class AlertaConsolaObservador implements Listener {

    private final Observable sujeto;

    /**
     * Construye el observador asociado a un sujeto observable.
     *
     * @param sujeto Sujeto observable del cual se leerá el estado (no debe ser nulo).
     */
    public AlertaConsolaObservador(Observable sujeto) {
        this.sujeto = Objects.requireNonNull(sujeto, "El sujeto observable no puede ser nulo");
    }

    @Override
    public void update() {
        EvaluacionPostura evaluacion = sujeto.getUltimaEvaluacionAlerta();
        if (evaluacion != null) {
            System.out.println(
                    "[ALERTA DE POSTURA - " + evaluacion.getEstado() + "] "
                    + "Lote #" + evaluacion.getNroLote()
                    + " (Semana " + evaluacion.getSemanasDeVida() + "): "
                    + "Postura real = " + String.format("%.2f", evaluacion.getPosturaReal()) + "% | "
                    + "Postura ideal = " + String.format("%.2f", evaluacion.getPosturaIdeal()) + "% | "
                    + "Diferencia = " + String.format("%.2f", evaluacion.getDiferencia()) + "%"
            );
        }
    }
}