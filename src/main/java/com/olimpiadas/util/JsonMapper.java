package com.olimpiadas.util;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

/**
 * Proveedor thread-safe y centralizado de la instancia unica de ObjectMapper.
 */
public final class JsonMapper {

    private static final ObjectMapper INSTANCE;

    static {
        INSTANCE = new ObjectMapper();
        INSTANCE.registerModule(new JavaTimeModule());
    }

    private JsonMapper() {
    }

    /**
     * Retorna la instancia unica y preconfigurada de ObjectMapper.
     *
     * @return ObjectMapper configurado con soporte para Java Time.
     */
    public static ObjectMapper get() {
        return INSTANCE;
    }
}
