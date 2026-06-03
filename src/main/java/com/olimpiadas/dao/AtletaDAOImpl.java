package com.olimpiadas.dao;

import com.olimpiadas.config.HikariCPDataSource;
import com.olimpiadas.model.Atleta;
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
 * Implementacion en base de datos PostgreSQL de la interfaz AtletaDAO.
 */
public class AtletaDAOImpl implements AtletaDAO {

    private static final Logger logger = LoggerFactory.getLogger(AtletaDAOImpl.class);

    private static final String SQL_INSERTAR =
        "INSERT INTO atletas (nombres, apellidos, disciplina, categoria, dni_pasaporte, delegacion, fecha_registro) " +
        "VALUES (?, ?, ?, ?, ?, ?, ?) " +
        "RETURNING id";

    private static final String SQL_EXISTE_DOCUMENTO =
        "SELECT COUNT(*) FROM atletas WHERE dni_pasaporte = ?";

    private static final String SQL_LISTAR =
        "SELECT id, nombres, apellidos, disciplina, categoria, dni_pasaporte, delegacion, fecha_registro " +
        "FROM atletas " +
        "WHERE activo = true " +
        "ORDER BY fecha_registro DESC";

    private static final String SQL_ELIMINAR =
        "UPDATE atletas SET activo = false WHERE id = ?";

    private static final String SQL_BUSCAR_POR_ID =
        "SELECT id, nombres, apellidos, disciplina, categoria, dni_pasaporte, delegacion, fecha_registro " +
        "FROM atletas " +
        "WHERE id = ? AND activo = true";

    private static final String SQL_ACTUALIZAR =
        "UPDATE atletas SET nombres = ?, apellidos = ?, disciplina = ?, categoria = ?, dni_pasaporte = ?, delegacion = ? " +
        "WHERE id = ? AND activo = true";


    @Override
    public boolean registrar(Atleta atleta) {
        try (Connection conn = HikariCPDataSource.getConexion();
             PreparedStatement ps = conn.prepareStatement(SQL_INSERTAR)) {

            ps.setString(1, atleta.getNombres());
            ps.setString(2, atleta.getApellidos());
            ps.setString(3, atleta.getDisciplina());
            ps.setString(4, atleta.getCategoria());
            ps.setString(5, atleta.getDniPasaporte());
            ps.setString(6, atleta.getDelegacion());
            ps.setTimestamp(7, Timestamp.valueOf(atleta.getFechaRegistro()));

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    int idGenerado = rs.getInt("id");
                    atleta.setId(idGenerado);
                    logger.info("[AtletaDAOImpl] Atleta registrado exitosamente con id: {}", idGenerado);
                    return true;
                }
            }

        } catch (SQLException e) {
            if ("23505".equals(e.getSQLState())) {
                logger.warn("[AtletaDAOImpl] Intento de duplicar documento: {}", atleta.getDniPasaporte());
            } else {
                logger.error("[AtletaDAOImpl] Error SQL al registrar atleta: {}", e.getMessage());
            }
        }
        return false;
    }

    @Override
    public boolean existePorDocumento(String dniPasaporte) {
        try (Connection conn = HikariCPDataSource.getConexion();
             PreparedStatement ps = conn.prepareStatement(SQL_EXISTE_DOCUMENTO)) {

            ps.setString(1, dniPasaporte);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }

        } catch (SQLException e) {
            logger.error("[AtletaDAOImpl] Error al verificar documento: {}", e.getMessage());
        }
        return false;
    }

    @Override
    public List<Atleta> listar() {
        List<Atleta> atletas = new ArrayList<>();
        try (Connection conn = HikariCPDataSource.getConexion();
             PreparedStatement ps = conn.prepareStatement(SQL_LISTAR);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                atletas.add(mapearAtleta(rs));
            }
            logger.info("[AtletaDAOImpl] Listado de atletas recuperado, total: {}", atletas.size());

        } catch (SQLException e) {
            logger.error("[AtletaDAOImpl] Error SQL en listar(): {}", e.getMessage());
        }
        return atletas;
    }

    @Override
    public boolean eliminar(int id) {
        try (Connection conn = HikariCPDataSource.getConexion();
             PreparedStatement ps = conn.prepareStatement(SQL_ELIMINAR)) {

            ps.setInt(1, id);
            int filas = ps.executeUpdate();
            logger.info("[AtletaDAOImpl] Baja logica de atleta con id: {}, filas afectadas: {}", id, filas);
            return filas > 0;

        } catch (SQLException e) {
            logger.error("[AtletaDAOImpl] Error SQL al eliminar atleta con id: {}", id, e);
        }
        return false;
    }

    private Atleta mapearAtleta(ResultSet rs) throws SQLException {
        Atleta a = new Atleta();
        a.setId(rs.getInt("id"));
        a.setNombres(rs.getString("nombres"));
        a.setApellidos(rs.getString("apellidos"));
        a.setDisciplina(rs.getString("disciplina"));
        a.setCategoria(rs.getString("categoria"));
        a.setDniPasaporte(rs.getString("dni_pasaporte"));
        a.setDelegacion(rs.getString("delegacion"));
        Timestamp ts = rs.getTimestamp("fecha_registro");
        if (ts != null) {
            a.setFechaRegistro(ts.toLocalDateTime());
        }
        return a;
    }

    @Override
    public Atleta buscarPorId(int id) {
        try (Connection conn = HikariCPDataSource.getConexion();
             PreparedStatement ps = conn.prepareStatement(SQL_BUSCAR_POR_ID)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapearAtleta(rs);
                }
            }

        } catch (SQLException e) {
            logger.error("[AtletaDAOImpl] Error SQL en buscarPorId() con id: {}", id, e);
        }
        return null;
    }

    @Override
    public boolean actualizar(Atleta atleta) {
        try (Connection conn = HikariCPDataSource.getConexion();
             PreparedStatement ps = conn.prepareStatement(SQL_ACTUALIZAR)) {

            ps.setString(1, atleta.getNombres());
            ps.setString(2, atleta.getApellidos());
            ps.setString(3, atleta.getDisciplina());
            ps.setString(4, atleta.getCategoria());
            ps.setString(5, atleta.getDniPasaporte());
            ps.setString(6, atleta.getDelegacion());
            ps.setInt(7, atleta.getId());

            int filas = ps.executeUpdate();
            logger.info("[AtletaDAOImpl] Atleta actualizado, id: {}, filas afectadas: {}", atleta.getId(), filas);
            return filas > 0;

        } catch (SQLException e) {
            logger.error("[AtletaDAOImpl] Error SQL en actualizar() con id: {}", atleta.getId(), e);
        }
        return false;
    }
}
