package com.olimpiadas.dto;

/**
 * DTO para la solicitud de registro o modificacion de atleta.
 */
public record AtletaRequestDTO(
    String nombres,
    String apellidos,
    String disciplina,
    String categoria,
    String documento,
    String paisCodigo
) {}
