package com.olimpiadas.service;

import com.olimpiadas.dao.CompetenciaDAO;
import com.olimpiadas.dto.CompetenciaResponseDTO;
import com.olimpiadas.model.Competencia;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Implementacion de la interfaz CompetenciaService.
 * Delega las operaciones de persistencia al CompetenciaDAO inyectado.
 */
public class CompetenciaServiceImpl implements CompetenciaService {

    private final CompetenciaDAO competenciaDAO;

    /**
     * Constructor parametrizado para inyeccion de dependencias (SOLID D).
     *
     * @param competenciaDAO la abstraccion del acceso a datos.
     */
    public CompetenciaServiceImpl(CompetenciaDAO competenciaDAO) {
        this.competenciaDAO = competenciaDAO;
    }

    @Override
    public List<CompetenciaResponseDTO> listarTodas() {
        return competenciaDAO.listarTodas().stream()
                .map(this::convertirADTO)
                .collect(Collectors.toList());
    }

    /**
     * Delega la persistencia de la competencia al DAO.
     * El estado ya viene calculado desde la capa de controlador (fuente unica de verdad).
     */
    @Override
    public void registrarCompetencia(Competencia competencia) throws SQLException {
        competenciaDAO.registrarCompetencia(competencia);
    }

    @Override
    public void finalizarCompetencia(int competenciaId, int oroId, int plataId, int bronceId) throws SQLException {
        competenciaDAO.finalizarCompetencia(competenciaId, oroId, plataId, bronceId);
    }

    @Override
    public java.util.Map<String, Integer> obtenerMetricasBanner() throws SQLException {
        return competenciaDAO.obtenerMetricasBanner();
    }

    private CompetenciaResponseDTO convertirADTO(Competencia c) {
        return new CompetenciaResponseDTO(
            c.getId(),
            c.getDisciplina(),
            c.getEvento(),
            c.getFase(),
            c.getFechaHora() != null ? c.getFechaHora().toString() : "",
            c.getLugar(),
            c.getEstado(),
            c.getOroAtletaNombre(),
            c.getOroAtletaPais(),
            c.getPlataAtletaNombre(),
            c.getPlataAtletaPais(),
            c.getBronceAtletaNombre(),
            c.getBronceAtletaPais()
        );
    }
}
