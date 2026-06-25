package com.olimpiadas.dto;

/**
 * DTO que representa el ranking analítico de medallas por delegación.
 */
public record MedalleroDTO(
    String pais_codigo,
    String pais_nombre,
    int oro,
    int plata,
    int bronce,
    int total
) {}
