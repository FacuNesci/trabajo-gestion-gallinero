package com.gallinero.util;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import com.google.gson.JsonPrimitive;
import com.google.gson.JsonSerializationContext;
import com.google.gson.JsonSerializer;
import com.google.gson.JsonSyntaxException;

import java.lang.reflect.Type;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

/**
 * Fábrica centralizada para obtener una instancia de {@link Gson} configurada
 * con soporte para {@link LocalDate} en formato ISO-8601 (yyyy-MM-dd).
 */
public final class GsonFactory {

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE;

    private GsonFactory(){
    }

    /**
     * Crea y devuelve una instancia de {@link Gson} lista para serializar y deserializar DTOs.
     *
     * @return Instancia configurada de {@link Gson}.
     */
    public static Gson crearGson(){
        GsonBuilder builder = new GsonBuilder();

        builder.serializeNulls();

        builder.registerTypeAdapter(LocalDate.class, new JsonSerializer<LocalDate>(){
            @Override
            public JsonElement serialize(LocalDate fecha, Type typeOfSrc, JsonSerializationContext context){
                if (fecha == null){
                    return null;
                }
                return new JsonPrimitive(fecha.format(FORMATTER));
            }
        });

        builder.registerTypeAdapter(LocalDate.class, new JsonDeserializer<LocalDate>(){
            @Override
            public LocalDate deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context)
                    throws JsonParseException {
                if (json == null || json.isJsonNull()){
                    return null;
                }
                String texto = json.getAsString();
                if (texto == null || texto.isBlank()){
                    return null;
                }
                try {
                    return LocalDate.parse(texto.trim(), FORMATTER);
                } catch (DateTimeParseException e) {
                    throw new JsonSyntaxException("El formato de la fecha debe ser yyyy-MM-dd", e);
                }
            }
        });

        return builder.create();
    }
}