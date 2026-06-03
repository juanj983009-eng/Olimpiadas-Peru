package com.olimpiadas.dto;

/**
 * DTO para capturar la petición de creación/registro de un atleta.
 */
public record AtletaRequestDTO(
    String nombres,
    String apellidos,
    String disciplina,
    String categoria,
    String documento, // Recibido como "documento" en el formulario
    String delegacion
) {}
