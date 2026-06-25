package com.olimpiadas.dto;

/**
 * DTO para la respuesta con la informacion estructurada del atleta.
 */
public record AtletaResponseDTO(
    int id,
    String nombres,
    String apellidos,
    String dni,
    String disciplina,
    String paisCodigo,
    String categoria,
    String fechaRegistro,
    boolean activo
) {}
