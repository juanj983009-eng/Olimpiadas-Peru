package com.olimpiadas.util;

import com.olimpiadas.dto.AtletaResponseDTO;
import com.olimpiadas.model.Atleta;

/**
 * Clase utilitaria de conversion limpia para transformar la entidad Atleta
 * a su correspondiente objeto de transferencia de datos AtletaResponseDTO.
 */
public final class AtletaMapper {

    private AtletaMapper() {
    }

    /**
     * Transforma un objeto de la entidad de persistencia Atleta a AtletaResponseDTO.
     *
     * @param atleta la entidad de persistencia.
     * @return el DTO correspondiente, o null si la entidad es nula.
     */
    public static AtletaResponseDTO toResponseDTO(Atleta atleta) {
        if (atleta == null) {
            return null;
        }
        return new AtletaResponseDTO(
            atleta.getId(),
            atleta.getNombres(),
            atleta.getApellidos(),
            atleta.getDniPasaporte(),
            atleta.getDisciplina(),
            atleta.getPaisCodigo(),
            atleta.getCategoria(),
            atleta.getFechaRegistro() != null ? atleta.getFechaRegistro().toString() : "",
            atleta.isActivo()
        );
    }
}
