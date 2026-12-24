package com.gallinero.util;

import com.gallinero.dto.PuntoCurvaPosturaDTO;
import com.google.gson.Gson;
import com.google.gson.JsonSyntaxException;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class GsonFactoryTest {

    @Test
    public void deserializarFechaValidaDevuelveLocalDate() {
        Gson gson = GsonFactory.crearGson();

        ContenedorFecha resultado = gson.fromJson(
                "{\"fechaProduccion\":\"2026-12-02\"}",
                ContenedorFecha.class
        );

        assertEquals(LocalDate.of(2026, 12, 2), resultado.fechaProduccion);
    }

    @Test
    public void deserializarFechaInvalidaLanzaJsonSyntaxException() {
        final Gson gson = GsonFactory.crearGson();

        JsonSyntaxException excepcion = assertThrows(JsonSyntaxException.class, new org.junit.jupiter.api.function.Executable() {
            @Override
            public void execute() throws Throwable {
                gson.fromJson("{\"fechaProduccion\":\"2026-13-45\"}", ContenedorFecha.class);
            }
        });
        assertTrue(excepcion.getMessage().contains("yyyy-MM-dd"));
    }

    @Test
    public void serializarPuntoCurvaConCamposNulosLosIncluyeEnElJson() {
        Gson gson = GsonFactory.crearGson();
        PuntoCurvaPosturaDTO punto = new PuntoCurvaPosturaDTO(
                null,
                1,
                null,
                0.0,
                null,
                "SIN_DATOS_REALES"
        );

        String json = gson.toJson(punto);

        assertTrue(json.contains("\"fechaProduccion\":null"));
        assertTrue(json.contains("\"posturaReal\":null"));
        assertTrue(json.contains("\"diferencia\":null"));
    }

    private static class ContenedorFecha {
        private LocalDate fechaProduccion;
    }
}
