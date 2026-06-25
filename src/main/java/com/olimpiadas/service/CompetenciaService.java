package com.olimpiadas.service;

import com.olimpiadas.dto.CompetenciaResponseDTO;
import com.olimpiadas.model.Competencia;
import java.sql.SQLException;
import java.util.List;

/**
 * Interfaz de servicio para la gestion del cronograma de competencias.
 * Declara operaciones de consulta, creacion y cierre de eventos.
 */
public interface CompetenciaService {

    /**
     * Obtiene el listado completo de competencias en formato DTO.
     *
     * @return List de CompetenciaResponseDTO.
     */
    List<CompetenciaResponseDTO> listarTodas();

    /**
     * Registra una nueva competencia con estado inicial PROGRAMADO.
     *
     * @param competencia objeto de dominio con los campos de creacion.
     * @throws SQLException si ocurre un error en la capa de persistencia.
     */
    void registrarCompetencia(Competencia competencia) throws SQLException;

    /**
     * Finaliza una competencia y asigna el podio olimpico de forma atomica.
     *
     * @param competenciaId identificador de la competencia.
     * @param oroId         ID del atleta ganador del oro.
     * @param plataId       ID del atleta ganador de la plata.
     * @param bronceId      ID del atleta ganador del bronce.
     * @throws SQLException si ocurre un error en la capa de persistencia.
     */
    void finalizarCompetencia(int competenciaId, int oroId, int plataId, int bronceId) throws SQLException;

    /**
     * Obtiene las metricas consolidadas para el banner de la pagina de inicio.
     *
     * @return Map con las metricas reales.
     * @throws SQLException si ocurre un error en la persistencia.
     */
    java.util.Map<String, Integer> obtenerMetricasBanner() throws SQLException;
}
