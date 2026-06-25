package com.olimpiadas.config;

import java.sql.Connection;
import java.sql.SQLException;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

/**
 * Componente de configuracion para la gestion del pool de conexiones HikariCP.
 * Provee conexiones concurrentes seguras y optimizadas para el acceso a datos.
 * Aplica politicas estrictas Fail-Fast segun el principio Twelve-Factor App.
 */
public class HikariCPDataSource {

    private static final HikariDataSource dataSource;

    static {
        HikariConfig config = new HikariConfig();

        // Recuperacion de variables de entorno de infraestructura
        String dbUrl  = System.getenv("DB_URL");
        String dbUser = System.getenv("DB_USER");
        String dbPass = System.getenv("DB_PASS");

        // Validacion estricta Fail-Fast para impedir despliegues incorrectos sin configuracion adecuada
        if (dbUrl == null || dbUrl.isBlank()) {
            throw new IllegalStateException("Fallo critico de inicio: La variable de entorno 'DB_URL' no esta definida.");
        }
        if (dbUser == null || dbUser.isBlank()) {
            throw new IllegalStateException("Fallo critico de inicio: La variable de entorno 'DB_USER' no esta definida.");
        }
        if (dbPass == null || dbPass.isBlank()) {
            throw new IllegalStateException("Fallo critico de inicio: La variable de entorno 'DB_PASS' no esta definida.");
        }

        config.setJdbcUrl(dbUrl);
        config.setUsername(dbUser);
        config.setPassword(dbPass);
        config.setDriverClassName("org.postgresql.Driver");

        // Configuraciones de dimensionamiento y timeouts optimizadas para entornos concurrentes
        config.setMaximumPoolSize(10);
        config.setMinimumIdle(2);
        config.setIdleTimeout(30000);
        config.setConnectionTimeout(20000);
        config.setMaxLifetime(1800000);

        dataSource = new HikariDataSource(config);
    }

    private HikariCPDataSource() {
    }

    /**
     * Obtiene una conexion activa del pool de conexiones.
     *
     * @return Connection lista para ejecutar operaciones SQL.
     * @throws SQLException si ocurre un error al obtener la conexion.
     */
    public static Connection getConexion() throws SQLException {
        return dataSource.getConnection();
    }

    /**
     * Libera los recursos del pool de conexiones al detener la aplicacion.
     */
    public static void shutdown() {
        if (dataSource != null && !dataSource.isClosed()) {
            dataSource.close();
        }
    }
}
