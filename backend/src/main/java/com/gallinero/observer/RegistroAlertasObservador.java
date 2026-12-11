package com.gallinero.observer;

import com.gallinero.model.EvaluacionPostura;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Observador concreto que consulta el estado del {@link Observable} mediante modelo Pull
 * y almacena un historial en memoria de las evaluaciones de postura críticas recibidas.
 */
public class RegistroAlertasObservador implements Listener {

    private final Observable sujeto;
    private final List<EvaluacionPostura> alertasRegistradas;

    /**
     * Construye el observador asociado a un sujeto observable.
     *
     * @param sujeto Sujeto observable del cual se leerá el estado (no debe ser nulo).
     */
    public RegistroAlertasObservador(Observable sujeto) {
        this.sujeto = Objects.requireNonNull(sujeto, "El sujeto observable no puede ser nulo");
        this.alertasRegistradas = new ArrayList<>();
    }

    @Override
    public void update() {
        EvaluacionPostura evaluacion = sujeto.getUltimaEvaluacionAlerta();
        if(evaluacion != null){
            alertasRegistradas.add(evaluacion);
        }
    }

    /**
     * Devuelve una vista inmodificable del historial de alertas capturadas.
     *
     * @return Lista de {@link EvaluacionPostura} recibidas.
     */
    public List<EvaluacionPostura> getAlertasRegistradas() {
        return Collections.unmodifiableList(alertasRegistradas);
    }
}