package com.olimpiadas.dao;

import com.olimpiadas.model.Competencia;
import java.sql.SQLException;
import java.util.List;

/**
 * Interfaz de acceso a datos para la gestion de competencias.
 * Declara operaciones de lectura, creacion y cierre transaccional.
 */
public interface CompetenciaDAO {

    /**
     * Obtiene todas las competencias ordenadas cronologicamente por fecha y hora.
     *
     * @return List de Competencia.
     */
    List<Competencia> listarTodas();

    /**
     * Persiste una nueva competencia con estado inicial 'PROGRAMADO'.
     *
     * @param competencia objeto con los campos de creacion obligatorios.
     * @throws SQLException si ocurre un error en la capa de persistencia.
     */
    void registrarCompetencia(Competencia competencia) throws SQLException;

    /**
     * Cierra una competencia de forma atomica asignando el podio olímpico.
     * Actualiza el estado a 'FINALIZADO' y los IDs de atletas ganadores.
     *
     * @param competenciaId identificador de la competencia a finalizar.
     * @param oroId         ID del atleta ganador de medalla de oro.
     * @param plataId       ID del atleta ganador de medalla de plata.
     * @param bronceId      ID del atleta ganador de medalla de bronce.
     * @throws SQLException si ocurre un error en la capa de persistencia.
     */
    void finalizarCompetencia(int competenciaId, int oroId, int plataId, int bronceId) throws SQLException;

    /**
     * Obtiene las metricas consolidadas para el banner de la pagina de inicio (Disciplinas, Atletas, Paises).
     *
     * @return Map con las metricas reales.
     * @throws SQLException si ocurre un error en la persistencia.
     */
    java.util.Map<String, Integer> obtenerMetricasBanner() throws SQLException;
}
