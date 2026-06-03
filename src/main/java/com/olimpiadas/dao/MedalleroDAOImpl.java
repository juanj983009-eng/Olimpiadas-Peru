package com.olimpiadas.dao;

import com.olimpiadas.config.HikariCPDataSource;
import com.olimpiadas.model.Medallero;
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
        "SELECT pais, oro, plata, bronce FROM medallero " +
        "ORDER BY oro DESC, plata DESC, bronce DESC, pais ASC";

    @Override
    public List<Medallero> obtenerMedallero() {
        List<Medallero> medalleros = new ArrayList<>();
        
        try (Connection conn = HikariCPDataSource.getConexion();
             PreparedStatement ps = conn.prepareStatement(SQL_OBTENER);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Medallero m = new Medallero();
                m.setPais(rs.getString("pais"));
                m.setOro(rs.getInt("oro"));
                m.setPlata(rs.getInt("plata"));
                m.setBronce(rs.getInt("bronce"));
                medalleros.add(m);
            }

        } catch (SQLException e) {
            logger.error("[MedalleroDAOImpl] Error al obtener medallero de base de datos: {}", e.getMessage());
        }

        return medalleros;
    }
}
