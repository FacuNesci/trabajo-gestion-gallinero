package com.gallinero.factory;

import com.gallinero.strategy.CurvaPosturaStrategy;

/**
 * Creator abstracto del patrón Factory Method.
 * Define el método de fabricación que las subclases concretas implementan
 * para instanciar la curva de postura correspondiente a cada raza.
 */
public abstract class CurvaPosturaCreator {

    /**
     * Factory Method que deben implementar los creadores concretos.
     *
     * @return Instancia concreta de {@link CurvaPosturaStrategy}.
     */
    public abstract CurvaPosturaStrategy crearCurvaPostura();
}
