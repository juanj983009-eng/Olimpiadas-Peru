package com.olimpiadas.service;

import com.olimpiadas.dto.MedalleroResponseDTO;
import java.util.List;

/**
 * Interfaz de servicio para la gestion del medallero de las Olimpiadas.
 */
public interface MedalleroService {

    /**
     * Obtiene el medallero completo mapeado a DTO con calculo de medallas totales.
     *
     * @return List de MedalleroResponseDTO.
     */
    List<MedalleroResponseDTO> obtenerMedallero();
}
