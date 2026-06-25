package com.olimpiadas.dao;

import com.olimpiadas.config.HikariCPDataSource;
import com.olimpiadas.model.Atleta;
import com.olimpiadas.exception.ValidacionNegocioException;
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
        "INSERT INTO atletas (nombres, apellidos, disciplina, categoria, dni_pasaporte, pais_codigo, fecha_registro) " +
        "VALUES (?, ?, ?, ?, ?, ?, ?) " +
        "RETURNING id";

    private static final String SQL_EXISTE_DOCUMENTO =
        "SELECT COUNT(*) FROM atletas WHERE dni_pasaporte = ?";

    private static final String SQL_LISTAR =
        "SELECT a.id, a.nombres, a.apellidos, a.disciplina, a.categoria, a.dni_pasaporte, p.codigo_iso AS pais_codigo, a.fecha_registro " +
        "FROM atletas a " +
        "INNER JOIN paises p ON a.pais_codigo = p.codigo_iso " +
        "WHERE a.activo = true " +
        "ORDER BY a.fecha_registro DESC";

    private static final String SQL_ELIMINAR =
        "UPDATE atletas SET activo = false WHERE id = ?";

    private static final String SQL_BUSCAR_POR_ID =
        "SELECT a.id, a.nombres, a.apellidos, a.disciplina, a.categoria, a.dni_pasaporte, p.codigo_iso AS pais_codigo, a.fecha_registro " +
        "FROM atletas a " +
        "INNER JOIN paises p ON a.pais_codigo = p.codigo_iso " +
        "WHERE a.id = ? AND a.activo = true";

    private static final String SQL_ACTUALIZAR =
        "UPDATE atletas SET nombres = ?, apellidos = ?, disciplina = ?, categoria = ?, dni_pasaporte = ?, pais_codigo = ? " +
        "WHERE id = ? AND activo = true";

    @Override
    public boolean registrar(Atleta atleta) {
        Connection conn = null;
        try {
            conn = HikariCPDataSource.getConexion();
            conn.setAutoCommit(false);

            try (PreparedStatement ps = conn.prepareStatement(SQL_INSERTAR)) {
                ps.setString(1, atleta.getNombres());
                ps.setString(2, atleta.getApellidos());
                ps.setString(3, atleta.getDisciplina());
                ps.setString(4, atleta.getCategoria());
                ps.setString(5, atleta.getDniPasaporte());
                ps.setString(6, atleta.getPaisCodigo());
                ps.setTimestamp(7, Timestamp.valueOf(atleta.getFechaRegistro()));

                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        int idGenerado = rs.getInt("id");
                        atleta.setId(idGenerado);
                    }
                }
                conn.commit();
                logger.info("[AtletaDAOImpl] Atleta registrado exitosamente con id: {}", atleta.getId());
                return true;
            } catch (SQLException e) {
                try {
                    conn.rollback();
                } catch (SQLException rollbackEx) {
                    logger.error("[AtletaDAOImpl] Fallo al revertir transaccion (rollback): {}", rollbackEx.getMessage());
                }
                throw e;
            }
        } catch (SQLException e) {
            if ("23505".equals(e.getSQLState())) {
                logger.warn("[AtletaDAOImpl] Intento de registrar documento duplicado: {}", atleta.getDniPasaporte());
                throw new ValidacionNegocioException("El documento de identidad ya se encuentra registrado.");
            }
            logger.error("[AtletaDAOImpl] Error de base de datos durante el registro de atleta: {}", e.getMessage());
            throw new RuntimeException("Error en la capa de persistencia al registrar atleta", e);
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException e) {
                    logger.error("[AtletaDAOImpl] Error al restablecer autocommit o cerrar conexion: {}", e.getMessage());
                }
            }
        }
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
            throw new RuntimeException("Error en la capa de persistencia al verificar existencia de documento", e);
        }
        return false;
    }

    @Override
    public List<Atleta> listar() {
        return listar(null, null);
    }

    @Override
    public List<Atleta> listar(String disciplina, String pais) {
        List<Atleta> atletas = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
            "SELECT a.id, a.nombres, a.apellidos, a.disciplina, a.categoria, a.dni_pasaporte, p.codigo_iso AS pais_codigo, a.fecha_registro " +
            "FROM atletas a " +
            "INNER JOIN paises p ON a.pais_codigo = p.codigo_iso " +
            "WHERE a.activo = true"
        );

        List<Object> params = new ArrayList<>();

        if (disciplina != null && !disciplina.trim().isEmpty() && !disciplina.equalsIgnoreCase("Todas")) {
            sql.append(" AND unaccent(LOWER(TRIM(a.disciplina))) = unaccent(LOWER(TRIM(?)))");
            params.add(disciplina);
        }

        if (pais != null && !pais.trim().isEmpty() && !pais.equalsIgnoreCase("Todas")) {
            sql.append(" AND LOWER(TRIM(p.codigo_iso)) = LOWER(TRIM(?))");
            params.add(pais);
        }

        sql.append(" ORDER BY a.fecha_registro DESC");

        try (Connection conn = HikariCPDataSource.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {

            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    atletas.add(mapearAtleta(rs));
                }
            }
            logger.info("[AtletaDAOImpl] Listado de atletas recuperado con filtros, total: {}", atletas.size());

        } catch (SQLException e) {
            logger.error("[AtletaDAOImpl] Error en listar() con filtros: {}", e.getMessage());
            throw new RuntimeException("Error en la capa de persistencia al listar atletas con filtros", e);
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
            logger.error("[AtletaDAOImpl] Error al eliminar atleta con id: {}", id, e.getMessage());
            throw new RuntimeException("Error en la capa de persistencia al dar de baja al atleta", e);
        }
    }

    private Atleta mapearAtleta(ResultSet rs) throws SQLException {
        Atleta a = new Atleta();
        a.setId(rs.getInt("id"));
        a.setNombres(rs.getString("nombres"));
        a.setApellidos(rs.getString("apellidos"));
        a.setDisciplina(rs.getString("disciplina"));
        a.setCategoria(rs.getString("categoria"));
        a.setDniPasaporte(rs.getString("dni_pasaporte"));
        a.setPaisCodigo(rs.getString("pais_codigo").trim());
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
            logger.error("[AtletaDAOImpl] Error en buscarPorId() con id: {}", id, e.getMessage());
            throw new RuntimeException("Error en la capa de persistencia al buscar atleta por ID", e);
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
            ps.setString(6, atleta.getPaisCodigo());
            ps.setInt(7, atleta.getId());

            int filas = ps.executeUpdate();
            logger.info("[AtletaDAOImpl] Atleta actualizado, id: {}, filas afectadas: {}", atleta.getId(), filas);
            return filas > 0;

        } catch (SQLException e) {
            if ("23505".equals(e.getSQLState())) {
                logger.warn("[AtletaDAOImpl] Intento de actualizar a documento duplicado: {}", atleta.getDniPasaporte());
                throw new ValidacionNegocioException("El documento de identidad ya se encuentra registrado.");
            }
            logger.error("[AtletaDAOImpl] Error en actualizar() con id: {}", atleta.getId(), e.getMessage());
            throw new RuntimeException("Error en la capa de persistencia al actualizar datos del atleta", e);
        }
    }
}
