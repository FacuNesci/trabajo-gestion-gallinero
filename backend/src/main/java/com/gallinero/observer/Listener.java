package com.gallinero.observer;

/**
 * Interfaz Observer del patrón Observer.
 * Define el contrato que deben implementar los observadores interesados
 * en recibir notificaciones ante cambios de estado en un {@link Observable}.
 */
public interface Listener {

    /**
     * Método invocado por el sujeto observable cuando ocurre un cambio de estado relevante.
     */
    void update();
}