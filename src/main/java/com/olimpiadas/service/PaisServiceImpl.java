package com.olimpiadas.service;

import com.olimpiadas.dao.PaisDAO;
import com.olimpiadas.dto.PaisResponseDTO;
import java.util.List;

/**
 * Implementacion de la interfaz PaisService.
 */
public class PaisServiceImpl implements PaisService {

    private final PaisDAO paisDAO;

    /**
     * Constructor parametrizado para inyeccion de dependencias (SOLID D).
     *
     * @param paisDAO abstraccion de persistencia para paises.
     */
    public PaisServiceImpl(PaisDAO paisDAO) {
        this.paisDAO = paisDAO;
    }

    @Override
    public List<PaisResponseDTO> listarTodos() {
        return paisDAO.listarTodos();
    }
}
