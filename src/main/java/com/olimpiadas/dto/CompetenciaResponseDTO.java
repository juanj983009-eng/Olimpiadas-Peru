package com.olimpiadas.dto;

/**
 * DTO para la transferencia de informacion estructurada de una competencia.
 * Contiene datos del podio asociados con nombres de atletas y codigos ISO de paises.
 */
public record CompetenciaResponseDTO(
    int id,
    String disciplina,
    String evento,
    String fase,
    String fechaHora,
    String lugar,
    String estado,
    String oroAtleta,
    String oroPais,
    String plataAtleta,
    String plataPais,
    String bronceAtleta,
    String broncePais
) {}
