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
        String sql = "SELECT p.codigo as pais_codigo, p.nombre as pais_nombre, " +
                     "COUNT(CASE WHEN r.medalla = 'ORO' THEN 1 END) as oro, " +
                     "COUNT(CASE WHEN r.medalla = 'PLATA' THEN 1 END) as plata, " +
                     "COUNT(CASE WHEN r.medalla = 'BRONCE' THEN 1 END) as bronce, " +
                     "COUNT(r.id) as total " +
                     "FROM paises p " +
                     "LEFT JOIN atletas a ON p.codigo = a.pais_codigo " +
                     "LEFT JOIN resultados_podio r ON a.id = r.atleta_id " +
                     "GROUP BY p.codigo, p.nombre " +
                     "HAVING COUNT(r.id) > 0 " +
                     "ORDER BY oro DESC, plata DESC, bronce DESC, total DESC";

        try (Connection conn = HikariCPDataSource.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql);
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
        }
        return ranking;
    }
}
