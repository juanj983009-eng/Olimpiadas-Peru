package com.olimpiadas.dao;

import com.olimpiadas.dto.PaisResponseDTO;
import java.util.List;

/**
 * Interfaz de acceso a datos para la tabla maestra de paises.
 */
public interface PaisDAO {

    /**
     * Obtiene la lista completa de paises registrados en el catalogo.
     *
     * @return List de PaisResponseDTO ordenados por nombre.
     */
    List<PaisResponseDTO> listarTodos();
}
