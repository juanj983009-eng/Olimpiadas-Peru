package com.olimpiadas.dto;

/**
 * DTO para la respuesta con la informacion estructurada del atleta.
 * Utilizado para el desacoplamiento de la capa de persistencia en la API REST.
 */
public record AtletaResponseDTO(
    int id,
    String nombres,
    String apellidos,
    String dni,
    String disciplina,
    String delegacion,
    String categoria,
    String fechaRegistro,
    boolean activo
) {}
