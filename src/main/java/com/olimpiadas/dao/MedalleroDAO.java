package com.olimpiadas.dao;

import com.olimpiadas.model.Medallero;
import java.util.List;

/**
 * Interfaz de acceso a datos para la gestion de persistencia del Medallero.
 */
public interface MedalleroDAO {

    /**
     * Obtiene el listado completo del medallero ordenado por medallas de oro, plata y bronce.
     *
     * @return List de Medallero.
     */
    List<Medallero> obtenerMedallero();
}
