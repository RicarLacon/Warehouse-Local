package org.example.avance2_proydcc.db;

import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class ConnectionFactory {

    private static final ConnectionFactory INSTANCE = new ConnectionFactory();

    private final String url;
    private final String user;
    private final String password;

    private ConnectionFactory() {
        Properties props = new Properties();

        try (InputStream in = Thread.currentThread()
                .getContextClassLoader()
                .getResourceAsStream("db.properties")) {

            if (in == null) {
                throw new IllegalStateException(
                        "No se encontró 'db.properties'.");
            }
            props.load(in);
        } catch (Exception error) {
            throw new RuntimeException("Error cargando db.properties: " + error.getMessage(), error);
        }

        this.url = trimOrNull(props.getProperty("db.url"));
        this.user = trimOrNull(props.getProperty("db.user"));
        String rawPassword = props.getProperty("db.password");
        this.password = rawPassword == null ? "" : rawPassword.trim();

        if (isBlank(url)) {
            throw new IllegalStateException("db.url es nulo o vacío. Revise src/main/resources/db.properties.");
        }
        if (!url.startsWith("jdbc:mysql://")) {
            throw new IllegalStateException("db.url inválida. Debe iniciar con jdbc:mysql:// -> " + url);
        }
        if (isBlank(user)) {
            throw new IllegalStateException("db.user es nulo o vacío. Revise db.properties.");
        }
    }

    public static ConnectionFactory getInstance() {
        return INSTANCE;
    }

    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }

    private static String trimOrNull(String s) {
        return s == null ? null : s.trim();
    }

    private static boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }

}
