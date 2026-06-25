package com.olimpiadas.dao;

import com.olimpiadas.dto.MedalleroResponseDTO;
import java.util.List;

/**
 * Interfaz de acceso a datos para la gestion de persistencia del Medallero.
 */
public interface MedalleroDAO {

    /**
     * Obtiene el listado completo del medallero en tiempo real calculado por la vista.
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
