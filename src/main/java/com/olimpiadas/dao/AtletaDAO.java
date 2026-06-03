package com.olimpiadas.dao;

import com.olimpiadas.model.Atleta;
import java.util.List;

/**
 * Interfaz de acceso a datos para la gestion de persistencia de la entidad Atleta.
 */
public interface AtletaDAO {

    /**
     * Registra un nuevo atleta en la base de datos.
     *
     * @param atleta objeto con la informacion a guardar.
     * @return true si la operacion fue exitosa, false en caso contrario.
     */
    boolean registrar(Atleta atleta);

    /**
     * Verifica la existencia de un atleta por su numero de documento.
     *
     * @param dniPasaporte documento de identidad a consultar.
     * @return true si ya existe un registro con dicho documento, false en caso contrario.
     */
    boolean existePorDocumento(String dniPasaporte);

    /**
     * Lista todos los atletas activos ordenados por fecha de registro descendente.
     *
     * @return List de atletas activos.
     */
    List<Atleta> listar();

    /**
     * Realiza una eliminacion logica (Soft Delete) de un atleta.
     *
     * @param id identificador unico del atleta.
     * @return true si la baja logica fue exitosa, false en caso contrario.
     */
    boolean eliminar(int id);

    /**
     * Busca un atleta activo por su identificador.
     *
     * @param id identificador del atleta.
     * @return Atleta si existe y esta activo, null en caso contrario.
     */
    Atleta buscarPorId(int id);

    /**
     * Actualiza los datos de un atleta en la base de datos.
     *
     * @param atleta objeto Atleta con los datos actualizados.
     * @return true si la actualizacion afecto al menos una fila, false en caso contrario.
     */
    boolean actualizar(Atleta atleta);
}
