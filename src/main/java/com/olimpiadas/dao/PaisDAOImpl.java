package com.olimpiadas.dao;

import com.olimpiadas.config.HikariCPDataSource;
import com.olimpiadas.dto.PaisResponseDTO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Implementacion en base de datos PostgreSQL de la interfaz PaisDAO.
 */
public class PaisDAOImpl implements PaisDAO {

    private static final Logger logger = LoggerFactory.getLogger(PaisDAOImpl.class);
    private static final String SQL_LISTAR_TODOS = "SELECT codigo_iso, nombre FROM paises ORDER BY nombre ASC";

    @Override
    public List<PaisResponseDTO> listarTodos() {
        List<PaisResponseDTO> paises = new ArrayList<>();
        try (Connection conn = HikariCPDataSource.getConexion();
             PreparedStatement ps = conn.prepareStatement(SQL_LISTAR_TODOS);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                paises.add(new PaisResponseDTO(
                    rs.getString("codigo_iso").trim(),
                    rs.getString("nombre")
                ));
            }
        } catch (SQLException e) {
            logger.error("Error al obtener la lista de paises de la base de datos: {}", e.getMessage());
            throw new RuntimeException("Error en la capa de persistencia al listar paises", e);
        }
        return paises;
    }
}
