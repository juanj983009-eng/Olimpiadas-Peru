package com.olimpiadas.dto;

/**
 * DTO para enviar la información del medallero con el total calculado de medallas.
 */
public record MedalleroResponseDTO(
    String pais,
    int oro,
    int plata,
    int bronce,
    int total
) {}
