package com.olimpiadas.service;

import com.olimpiadas.dao.MedalleroDAO;
import com.olimpiadas.dto.MedalleroResponseDTO;

import java.util.List;

/**
 * Implementacion de la interfaz MedalleroService.
 * Consulta los totales calculados dinamicamente desde la base de datos.
 */
public class MedalleroServiceImpl implements MedalleroService {

    private final MedalleroDAO medalleroDAO;

    /**
     * Constructor parametrizado para inyeccion de dependencias (SOLID D).
     *
     * @param medalleroDAO la abstraccion del acceso a datos.
     */
    public MedalleroServiceImpl(MedalleroDAO medalleroDAO) {
        this.medalleroDAO = medalleroDAO;
    }

    @Override
    public List<com.olimpiadas.dto.MedalleroResponseDTO> obtenerMedallero() {
        return medalleroDAO.obtenerMedallero();
    }

    @Override
    public List<com.olimpiadas.dto.MedalleroDTO> obtenerRankingOficial() throws java.sql.SQLException {
        return medalleroDAO.obtenerRankingOficial();
    }
}
