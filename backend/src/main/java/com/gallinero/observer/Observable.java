package com.gallinero.observer;

import com.gallinero.model.EvaluacionPostura;

/**
 * Interfaz Subject del patrón Observer (modelo Pull).
 * Define las operaciones para suscribir, desuscribir y notificar a los {@link Listener},
 * además de exponer el estado relevante para que los observadores lo consulten.
 */
public interface Observable {

    /**
     * Registra un nuevo observador para recibir notificaciones.
     *
     * @param obs Observador a suscribir (no debe ser nulo).
     */
    void addObservador(Listener obs);

    /**
     * Elimina un observador previamente suscrito.
     *
     * @param obs Observador a desuscribir.
     */
    void removeObservador(Listener obs);

    /**
     * Notifica a todos los observadores suscritos invocando {@link Listener#update()}.
     */
    void notifyObservers();

    /**
     * Devuelve la última evaluación de postura anómala registrada (modelo Pull).
     *
     * @return Última {@link EvaluacionPostura} que disparó la alerta, o {@code null} si aún no hubo alertas.
     */
    EvaluacionPostura getUltimaEvaluacionAlerta();
}