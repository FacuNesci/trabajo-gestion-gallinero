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

    /**
     * Método auxiliar de fábrica para obtener el creador concreto según el nombre de la raza.
     *
     * @param raza Nombre de la raza ({@code "LOHMANN_BROWN"} o {@code "RHODE_ISLAND_RED"}).
     * @return Subclase concreta de {@link CurvaPosturaCreator}.
     * @throws IllegalArgumentException Si la raza es nula, vacía o desconocida.
     */
    public static CurvaPosturaCreator obtenerCreator(String raza) {
        if (raza == null || raza.isBlank()) {
            throw new IllegalArgumentException("La raza del lote no puede ser nula ni vacía.");
        }
        String razaNormalizada = raza.trim().toUpperCase().replace(" ", "_");
        if (razaNormalizada.equals("LOHMANN_BROWN")) {
            return new LohmannBrownCreator();
        } else if (razaNormalizada.equals("RHODE_ISLAND_RED")) {
            return new RhodeIslandRedCreator();
        } else {
            throw new IllegalArgumentException("Raza de lote no soportada: " + raza);
        }
    }


}
