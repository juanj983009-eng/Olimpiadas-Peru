package com.olimpiadas.service;

import com.olimpiadas.dao.MedalleroDAO;
import com.olimpiadas.dao.MedalleroDAOImpl;
import com.olimpiadas.dto.MedalleroResponseDTO;
import com.olimpiadas.model.Medallero;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Implementacion de la interfaz MedalleroService.
 * Calcula los totales de medallas por pais.
 */
public class MedalleroServiceImpl implements MedalleroService {

    private final MedalleroDAO medalleroDAO;

    public MedalleroServiceImpl() {
        this.medalleroDAO = new MedalleroDAOImpl();
    }

    public MedalleroServiceImpl(MedalleroDAO medalleroDAO) {
        this.medalleroDAO = medalleroDAO;
    }

    @Override
    public List<MedalleroResponseDTO> obtenerMedallero() {
        return medalleroDAO.obtenerMedallero().stream()
                .map(this::convertirADTO)
                .collect(Collectors.toList());
    }

    private MedalleroResponseDTO convertirADTO(Medallero m) {
        int total = m.getOro() + m.getPlata() + m.getBronce();
        return new MedalleroResponseDTO(
            m.getPais(),
            m.getOro(),
            m.getPlata(),
            m.getBronce(),
            total
        );
    }
}
