package com.olimpiadas.dao;

import com.olimpiadas.config.HikariCPDataSource;
import com.olimpiadas.model.Competencia;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

/**
 * Implementacion JDBC pura de la interfaz CompetenciaDAO sobre PostgreSQL.
 * Gestiona operaciones de lectura, creacion y cierre transaccional de competencias.
 */
public class CompetenciaDAOImpl implements CompetenciaDAO {

    private static final Logger logger = LoggerFactory.getLogger(CompetenciaDAOImpl.class);

    private static final String SQL_LISTAR =
        "SELECT " +
        "    c.id, c.disciplina, c.evento, c.fase, c.fecha_hora, c.lugar, c.estado, " +
        "    c.atleta_oro_id, c.atleta_plata_id, c.atleta_bronce_id, " +
        "    ao.nombres AS oro_nombres, ao.apellidos AS oro_apellidos, po.codigo_iso AS oro_pais, " +
        "    ap.nombres AS plata_nombres, ap.apellidos AS plata_apellidos, pp.codigo_iso AS plata_pais, " +
        "    ab.nombres AS bronce_nombres, ab.apellidos AS bronce_apellidos, pb.codigo_iso AS bronce_pais " +
        "FROM competencias c " +
        "LEFT JOIN atletas ao ON c.atleta_oro_id = ao.id " +
        "LEFT JOIN paises po ON ao.pais_codigo = po.codigo_iso " +
        "LEFT JOIN atletas ap ON c.atleta_plata_id = ap.id " +
        "LEFT JOIN paises pp ON ap.pais_codigo = pp.codigo_iso " +
        "LEFT JOIN atletas ab ON c.atleta_bronce_id = ab.id " +
        "LEFT JOIN paises pb ON ab.pais_codigo = pb.codigo_iso " +
        "ORDER BY c.fecha_hora ASC";

    private static final String SQL_INSERTAR =
        "INSERT INTO competencias (disciplina, evento, fase, fecha_hora, lugar, estado) " +
        "VALUES (?, ?, ?, ?, ?, ?)";

    private static final String SQL_FINALIZAR =
        "UPDATE competencias " +
        "SET estado = 'FINALIZADO', " +
        "    atleta_oro_id = ?, " +
        "    atleta_plata_id = ?, " +
        "    atleta_bronce_id = ? " +
        "WHERE id = ?";

    @Override
    public List<Competencia> listarTodas() {
        List<Competencia> competencias = new ArrayList<>();
        try (Connection conn = HikariCPDataSource.getConexion();
             PreparedStatement ps = conn.prepareStatement(SQL_LISTAR);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Competencia c = new Competencia();
                c.setId(rs.getInt("id"));
                c.setDisciplina(rs.getString("disciplina"));
                c.setEvento(rs.getString("evento"));
                c.setFase(rs.getString("fase"));

                Timestamp ts = rs.getTimestamp("fecha_hora");
                if (ts != null) {
                    c.setFechaHora(ts.toLocalDateTime());
                }

                c.setLugar(rs.getString("lugar"));
                c.setEstado(rs.getString("estado"));

                // Atleta Oro
                int oroId = rs.getInt("atleta_oro_id");
                if (!rs.wasNull()) {
                    c.setAtletaOroId(oroId);
                    c.setOroAtletaNombre(rs.getString("oro_nombres").trim() + " " + rs.getString("oro_apellidos").trim());
                    c.setOroAtletaPais(rs.getString("oro_pais").trim());
                }

                // Atleta Plata
                int plataId = rs.getInt("atleta_plata_id");
                if (!rs.wasNull()) {
                    c.setAtletaPlataId(plataId);
                    c.setPlataAtletaNombre(rs.getString("plata_nombres").trim() + " " + rs.getString("plata_apellidos").trim());
                    c.setPlataAtletaPais(rs.getString("plata_pais").trim());
                }

                // Atleta Bronce
                int bronceId = rs.getInt("atleta_bronce_id");
                if (!rs.wasNull()) {
                    c.setAtletaBronceId(bronceId);
                    c.setBronceAtletaNombre(rs.getString("bronce_nombres").trim() + " " + rs.getString("bronce_apellidos").trim());
                    c.setBronceAtletaPais(rs.getString("bronce_pais").trim());
                }

                competencias.add(c);
            }
            logger.info("Listado de competencias recuperado, total: {}", competencias.size());
        } catch (SQLException e) {
            logger.error("Error en la capa de datos al listar competencias: {}", e.getMessage());
            throw new RuntimeException("Error en la capa de persistencia al listar competencias", e);
        }
        return competencias;
    }

    /**
     * Persiste una nueva competencia con el estado cronologico ya calculado por el controlador.
     * Utiliza PreparedStatement para prevenir inyeccion SQL.
     */
    @Override
    public void registrarCompetencia(Competencia competencia) throws SQLException {
        try (Connection conn = HikariCPDataSource.getConexion();
             PreparedStatement ps = conn.prepareStatement(SQL_INSERTAR)) {

            ps.setString(1, competencia.getDisciplina().trim());
            ps.setString(2, competencia.getEvento().trim());
            ps.setString(3, competencia.getFase().trim());
            ps.setTimestamp(4, Timestamp.valueOf(competencia.getFechaHora()));
            ps.setString(5, competencia.getLugar().trim());
            ps.setString(6, competencia.getEstado());

            int filasAfectadas = ps.executeUpdate();
            if (filasAfectadas == 0) {
                throw new SQLException("La insercion de la competencia no afecto ninguna fila.");
            }
            logger.info("Competencia '{}' registrada correctamente.", competencia.getEvento());
        }
    }

    /**
     * Cierra una competencia de forma atomica asignando el podio olimpico.
     * La transaccion es gestionada explicitamente para garantizar atomicidad.
     */
    @Override
    public void finalizarCompetencia(int competenciaId, int oroId, int plataId, int bronceId) throws SQLException {
        try (Connection conn = HikariCPDataSource.getConexion()) {
            conn.setAutoCommit(false);
            try (PreparedStatement ps = conn.prepareStatement(SQL_FINALIZAR)) {
                ps.setInt(1, oroId);
                ps.setInt(2, plataId);
                ps.setInt(3, bronceId);
                ps.setInt(4, competenciaId);

                int filasAfectadas = ps.executeUpdate();
                if (filasAfectadas == 0) {
                    conn.rollback();
                    throw new SQLException("No se encontro la competencia con ID: " + competenciaId);
                }
                conn.commit();
                logger.info("Competencia ID {} finalizada con podio: Oro={}, Plata={}, Bronce={}.",
                            competenciaId, oroId, plataId, bronceId);
            } catch (SQLException e) {
                conn.rollback();
                logger.error("Error al finalizar competencia ID {}: {}", competenciaId, e.getMessage());
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    @Override
    public java.util.Map<String, Integer> obtenerMetricasBanner() throws SQLException {
        java.util.Map<String, Integer> metricas = new java.util.HashMap<>();
        String sql = "SELECT " +
                     "  (SELECT COUNT(DISTINCT disciplina) FROM atletas) as total_disciplinas, " +
                     "  (SELECT COUNT(*) FROM atletas) as total_atletas, " +
                     "  (SELECT COUNT(DISTINCT pais_codigo) FROM atletas) as total_paises";
        
        try (Connection conn = HikariCPDataSource.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            
            if (rs.next()) {
                metricas.put("disciplinas", rs.getInt("total_disciplinas"));
                metricas.put("atletas", rs.getInt("total_atletas"));
                metricas.put("paises", rs.getInt("total_paises"));
            }
        } catch (SQLException e) {
            logger.error("Error al obtener metricas del banner: {}", e.getMessage());
            throw e;
        }
        return metricas;
    }
}
