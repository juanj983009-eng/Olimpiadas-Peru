package com.olimpiadas.service;

import com.olimpiadas.dto.PaisResponseDTO;
import java.util.List;

/**
 * Interfaz de servicio para la gestion del catalogo de paises.
 */
public interface PaisService {

    /**
     * Obtiene la lista completa de paises ordenados alfabeticamente.
     *
     * @return List de PaisResponseDTO.
     */
    List<PaisResponseDTO> listarTodos();
}
