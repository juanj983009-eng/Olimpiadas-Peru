package com.olimpiadas.service;

import com.olimpiadas.dto.AtletaRequestDTO;
import com.olimpiadas.dto.AtletaResponseDTO;

import java.util.List;

/**
 * Interfaz de servicio para la logica de negocio relacionada con los atletas.
 */
public interface AtletaService {

    /**
     * Registra un nuevo atleta validando sus datos y unicidad.
     *
     * @param dto datos de registro del atleta.
     * @return true si el registro fue exitoso, false en caso contrario.
     */
    boolean registrarAtleta(AtletaRequestDTO dto);

    /**
     * Verifica si existe un atleta por su numero de documento.
     *
     * @param dniPasaporte documento a verificar.
     * @return true si ya existe, false en caso contrario.
     */
    boolean existePorDocumento(String dniPasaporte);

    List<AtletaResponseDTO> listarAtletas();

    /**
     * Obtiene el listado de atletas filtrados por disciplina y país, formateados como DTOs.
     *
     * @param disciplina disciplina del atleta a filtrar.
     * @param pais código del país del atleta a filtrar.
     * @return List de AtletaResponseDTO.
     */
    List<AtletaResponseDTO> listarAtletas(String disciplina, String pais);

    /**
     * Realiza la baja logica de un atleta.
     *
     * @param id identificador unico del atleta.
     * @return true si la operacion fue exitosa, false en caso contrario.
     */
    boolean eliminarAtleta(int id);

    /**
     * Busca un atleta activo por su ID y lo devuelve como DTO.
     *
     * @param id identificador unico del atleta.
     * @return AtletaResponseDTO si se encuentra, null en caso contrario.
     */
    AtletaResponseDTO buscarPorId(int id);

    /**
     * Actualiza los datos de un atleta activo aplicando validaciones.
     *
     * @param id  identificador unico del atleta a actualizar.
     * @param dto nuevos datos de actualizacion.
     * @return true si la operacion fue exitosa, false en caso contrario.
     */
    boolean actualizarAtleta(int id, AtletaRequestDTO dto);
}
