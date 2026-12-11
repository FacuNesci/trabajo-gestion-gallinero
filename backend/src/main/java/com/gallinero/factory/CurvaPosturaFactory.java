package com.gallinero.factory;

import com.gallinero.strategy.CurvaPosturaStrategy;

/**
 * Fábrica simple que selecciona el creator concreto según la raza del lote
 * y devuelve la estrategia de curva de postura correspondiente.
 */
public class CurvaPosturaFactory {

    /**
     * Obtiene la estrategia de postura correspondiente a la raza indicada.
     *
     * @param raza Nombre de la raza del lote.
     * @return Estrategia concreta de curva de postura.
     * @throws IllegalArgumentException Si la raza es nula, vacía o no está soportada.
     */
    public static CurvaPosturaStrategy obtenerEstrategia(String raza) {
        if (raza == null || raza.isBlank()) {
            throw new IllegalArgumentException("La raza del lote no puede ser nula ni vacía.");
        }

        String razaNormalizada = raza.trim().toUpperCase().replace(" ", "_");
        CurvaPosturaCreator creator = null;
        if (razaNormalizada.equals("LOHMANN_BROWN")) {
            creator = new LohmannBrownCreator();
        } else if (razaNormalizada.equals("RHODE_ISLAND_RED")) {
            creator = new RhodeIslandRedCreator();
        } else {
            throw new IllegalArgumentException("Raza de lote no soportada: " + raza);
        }

        return creator.crearCurvaPostura();
    }
}
