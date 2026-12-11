package com.gallinero.observer;

import com.gallinero.model.EvaluacionPostura;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Sujeto concreto del patrón Observer encargado de mantener la lista de observadores
 * y notificar cuando la postura de un lote cae en estado {@code ALERTA} o {@code CRITICO}.
 */
public class MonitorPosturaSujeto implements Observable {

    private final List<Listener> observadores;
    private EvaluacionPostura ultimaEvaluacionAlerta;

    /**
     * Construye un nuevo sujeto observable con la lista de suscriptores vacía.
     */
    public MonitorPosturaSujeto() {
        this.observadores = new ArrayList<>();
        this.ultimaEvaluacionAlerta = null;
    }

    /**
     * Registra una evaluación anómala como nuevo estado del sujeto y notifica
     * automáticamente a todos los observadores suscritos.
     *
     * @param evaluacion Evaluación de postura con estado {@code ALERTA} o {@code CRITICO}.
     * @throws IllegalArgumentException Si {@code evaluacion} es nula.
     */
    public void registrarAlertaPostura(EvaluacionPostura evaluacion) {
        if(evaluacion == null){
            throw new IllegalArgumentException("La evaluacion de postura no debe ser nula");
        }
        this.ultimaEvaluacionAlerta = evaluacion;
        notifyObservers();
    }

    @Override
    public void addObservador(Listener obs) {
        Objects.requireNonNull(obs, "El observador no puede ser nulo");
        if(!observadores.contains(obs)){
            observadores.add(obs);
        }
    }
    

    @Override
    public void removeObservador(Listener obs) {
        if(obs != null){
            observadores.remove(obs);
        }
    }

    @Override
    public void notifyObservers() {
        for (int i = 0; i < observadores.size(); i++) {
            Listener obs = observadores.get(i);
            obs.update();
        }
    }

    @Override
    public EvaluacionPostura getUltimaEvaluacionAlerta() {
        return ultimaEvaluacionAlerta;
    }
}