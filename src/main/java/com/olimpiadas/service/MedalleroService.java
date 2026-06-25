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

    /**
     * Obtiene el ranking oficial de medallas por delegación mediante agregación analítica.
     *
     * @return List de MedalleroDTO.
     * @throws java.sql.SQLException si ocurre un error en la base de datos.
     */
    List<com.olimpiadas.dto.MedalleroDTO> obtenerRankingOficial() throws java.sql.SQLException;
}
