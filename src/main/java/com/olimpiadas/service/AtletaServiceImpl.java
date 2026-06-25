package com.olimpiadas.service;

import com.olimpiadas.dao.AtletaDAO;
import com.olimpiadas.dto.AtletaRequestDTO;
import com.olimpiadas.dto.AtletaResponseDTO;
import com.olimpiadas.model.Atleta;
import com.olimpiadas.exception.ResourceNotFoundException;
import com.olimpiadas.exception.ValidacionNegocioException;
import com.olimpiadas.util.AtletaMapper;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Implementacion de la interfaz AtletaService.
 * Coordina las validaciones y el flujo de persistencia para atletas.
 */
public class AtletaServiceImpl implements AtletaService {

    private static final Logger logger = LoggerFactory.getLogger(AtletaServiceImpl.class);
    private final AtletaDAO atletaDAO;

    /**
     * Constructor parametrizado que inyecta la implementacion de persistencia.
     * Cumple con el principio de Inversion de Dependencias (SOLID D).
     *
     * @param atletaDAO abstraccion del acceso a datos para atletas.
     */
    public AtletaServiceImpl(AtletaDAO atletaDAO) {
        this.atletaDAO = atletaDAO;
    }

    @Override
    public boolean registrarAtleta(AtletaRequestDTO dto) {
        logger.info("[AtletaServiceImpl] Iniciando registro de atleta: {} {}", dto.nombres(), dto.apellidos());

        String documento = dto.documento() != null ? dto.documento().strip() : "";
        String paisCodigo = dto.paisCodigo() != null ? dto.paisCodigo().strip() : "";

        if (paisCodigo.equalsIgnoreCase("PER")) {
            if (!documento.matches("^[0-9]{8}$")) {
                logger.warn("[AtletaServiceImpl] DNI invalido para delegacion Peru: {}", documento);
                throw new ValidacionNegocioException("El DNI para la delegacion de Peru debe contener exactamente 8 digitos numericos.");
            }
        } else {
            if (!documento.matches("^[a-zA-Z0-9]{1,15}$")) {
                logger.warn("[AtletaServiceImpl] Pasaporte invalido para delegacion {}: {}", paisCodigo, documento);
                throw new ValidacionNegocioException("El pasaporte para delegaciones internacionales debe ser alfanumerico y tener un maximo de 15 caracteres.");
            }
        }

        // Se elimina la verificación previa existePorDocumento para evitar condiciones de carrera (TOCTOU).
        // Se confía en la restricción UNIQUE de la base de datos controlada desde la capa DAO.

        Atleta atleta = new Atleta(
            dto.nombres().strip(),
            dto.apellidos().strip(),
            dto.disciplina().strip(),
            dto.categoria().strip(),
            documento,
            paisCodigo
        );

        boolean exito = atletaDAO.registrar(atleta);
        if (exito) {
            logger.info("[AtletaServiceImpl] Atleta registrado con id: {}", atleta.getId());
        } else {
            logger.error("[AtletaServiceImpl] Error al registrar atleta en persistencia.");
        }
        return exito;
    }

    @Override
    public boolean existePorDocumento(String dniPasaporte) {
        if (dniPasaporte == null || dniPasaporte.isBlank()) {
            return false;
        }
        return atletaDAO.existePorDocumento(dniPasaporte.strip());
    }

    @Override
    public List<AtletaResponseDTO> listarAtletas() {
        logger.info("[AtletaServiceImpl] Obteniendo listado de atletas.");
        return atletaDAO.listar().stream()
                .map(AtletaMapper::toResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<AtletaResponseDTO> listarAtletas(String disciplina, String pais) {
        logger.info("[AtletaServiceImpl] Obteniendo listado de atletas con filtros: {} / {}", disciplina, pais);
        return atletaDAO.listar(disciplina, pais).stream()
                .map(AtletaMapper::toResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    public boolean eliminarAtleta(int id) {
        logger.info("[AtletaServiceImpl] Solicitud de baja logica para atleta con id: {}", id);
        Atleta existente = atletaDAO.buscarPorId(id);
        if (existente == null) {
            logger.warn("[AtletaServiceImpl] No se pudo realizar la baja logica, id {} no encontrado.", id);
            throw new ResourceNotFoundException("No se encontro el atleta con el ID especificado.");
        }
        boolean exito = atletaDAO.eliminar(id);
        if (exito) {
            logger.info("[AtletaServiceImpl] Baja logica exitosa para id: {}", id);
        } else {
            logger.warn("[AtletaServiceImpl] No se pudo realizar la baja logica para id: {}", id);
        }
        return exito;
    }

    @Override
    public AtletaResponseDTO buscarPorId(int id) {
        logger.info("[AtletaServiceImpl] Buscando atleta con id: {}", id);
        Atleta a = atletaDAO.buscarPorId(id);
        if (a == null) {
            logger.warn("[AtletaServiceImpl] Atleta con id {} no encontrado.", id);
            throw new ResourceNotFoundException("No se encontro el atleta con el ID especificado.");
        }
        return AtletaMapper.toResponseDTO(a);
    }

    @Override
    public boolean actualizarAtleta(int id, AtletaRequestDTO dto) {
        logger.info("[AtletaServiceImpl] Iniciando actualizacion de atleta id: {}", id);

        Atleta existente = atletaDAO.buscarPorId(id);
        if (existente == null) {
            logger.warn("[AtletaServiceImpl] Intento de actualizar atleta no existente, id: {}", id);
            throw new ResourceNotFoundException("No se encontro el atleta especificado.");
        }

        String documento = dto.documento() != null ? dto.documento().strip() : "";
        String paisCodigo = dto.paisCodigo() != null ? dto.paisCodigo().strip() : "";

        if (paisCodigo.equalsIgnoreCase("PER")) {
            if (!documento.matches("^[0-9]{8}$")) {
                logger.warn("[AtletaServiceImpl] DNI invalido para actualizacion: {}", documento);
                throw new ValidacionNegocioException("El DNI para la delegacion de Peru debe contener exactamente 8 digitos numericos.");
            }
        } else {
            if (!documento.matches("^[a-zA-Z0-9]{1,15}$")) {
                logger.warn("[AtletaServiceImpl] Pasaporte invalido para actualizacion {}: {}", paisCodigo, documento);
                throw new ValidacionNegocioException("El pasaporte para delegaciones internacionales debe ser alfanumerico y tener un maximo de 15 caracteres.");
            }
        }

        if (!existente.getDniPasaporte().equalsIgnoreCase(documento)) {
            if (atletaDAO.existePorDocumento(documento)) {
                logger.warn("[AtletaServiceImpl] El nuevo documento ya esta registrado: {}", documento);
                throw new ValidacionNegocioException("El documento '" + documento + "' ya esta registrado.");
            }
        }

        existente.setNombres(dto.nombres().strip());
        existente.setApellidos(dto.apellidos().strip());
        existente.setDisciplina(dto.disciplina().strip());
        existente.setCategoria(dto.categoria().strip());
        existente.setDniPasaporte(documento);
        existente.setPaisCodigo(paisCodigo);

        boolean exito = atletaDAO.actualizar(existente);
        if (exito) {
            logger.info("[AtletaServiceImpl] Atleta con id {} actualizado con exito.", id);
        } else {
            logger.error("[AtletaServiceImpl] Error al guardar cambios del atleta en base de datos.");
        }
        return exito;
    }
}
