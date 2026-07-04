package com.olimpiadas.dao;

import com.olimpiadas.config.HikariCPDataSource;
import com.olimpiadas.dto.MedalleroResponseDTO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Implementacion en base de datos PostgreSQL de la interfaz MedalleroDAO.
 */
public class MedalleroDAOImpl implements MedalleroDAO {

    private static final Logger logger = LoggerFactory.getLogger(MedalleroDAOImpl.class);

    private static final String SQL_OBTENER =
        "SELECT codigo_iso, pais, oro, plata, bronce, total FROM vista_medallero";

    @Override
    public List<MedalleroResponseDTO> obtenerMedallero() {
        List<MedalleroResponseDTO> medalleros = new ArrayList<>();
        
        try (Connection conn = HikariCPDataSource.getConexion();
             PreparedStatement ps = conn.prepareStatement(SQL_OBTENER);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                // Mapeo limpio y directo a MedalleroResponseDTO usando las columnas calculadas de la vista
                medalleros.add(new MedalleroResponseDTO(
                    rs.getString("pais").trim(),
                    rs.getInt("oro"),
                    rs.getInt("plata"),
                    rs.getInt("bronce"),
                    rs.getInt("total")
                ));
            }

        } catch (SQLException e) {
            logger.error("[MedalleroDAOImpl] Error al obtener medallero de vista_medallero: {}", e.getMessage());
            throw new RuntimeException("Error en la capa de persistencia al obtener medallero", e);
        }

        return medalleros;
    }

    @Override
    public List<com.olimpiadas.dto.MedalleroDTO> obtenerRankingOficial() throws java.sql.SQLException {
        List<com.olimpiadas.dto.MedalleroDTO> ranking = new ArrayList<>();

        // Consulta limpia sobre vista_medallero — fuente de verdad oficial del esquema.
        // La vista filtra internamente países sin medallas mediante COALESCE(x, 0)
        // y ordena por oro DESC, plata DESC, bronce DESC, pais ASC.
        final String SQL_RANKING =
            "SELECT codigo_iso   AS pais_codigo, " +
            "       pais         AS pais_nombre, " +
            "       oro, plata, bronce, total " +
            "FROM   vista_medallero " +
            "WHERE  total > 0 " +
            "ORDER BY oro DESC, plata DESC, bronce DESC, pais ASC";

        try (Connection conn = HikariCPDataSource.getConexion();
             PreparedStatement ps = conn.prepareStatement(SQL_RANKING);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                ranking.add(new com.olimpiadas.dto.MedalleroDTO(
                    rs.getString("pais_codigo").trim(),
                    rs.getString("pais_nombre").trim(),
                    rs.getInt("oro"),
                    rs.getInt("plata"),
                    rs.getInt("bronce"),
                    rs.getInt("total")
                ));
            }

        } catch (SQLException e) {
            logger.error("[MedalleroDAOImpl] Error al obtener ranking oficial desde vista_medallero: {}", e.getMessage());
            return java.util.Collections.emptyList();
        }

        return ranking;
    }
}
