package com.gallinero.config;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Properties;

public final class DatabaseConfig {

    private static final String PROPERTIES_FILE = "/db.properties";
    private static final Properties PROPERTIES = loadProperties();

    private DatabaseConfig() {
    }

    public static Connection getConnection() throws SQLException {
        String url = "jdbc:postgresql://" + required("db.host")
                + ":" + required("db.port")
                + "/" + required("db.name");

        Connection connection = DriverManager.getConnection(url, required("db.user"), required("db.password"));
        String schema = PROPERTIES.getProperty("db.schema");

        if (schema != null && !schema.isBlank()) {
            if (!schema.matches("[A-Za-z_][A-Za-z0-9_]*")) {
                connection.close();
                throw new SQLException("Nombre de esquema inválido: " + schema);
            }
            try (Statement statement = connection.createStatement()) {
                statement.execute("SET search_path TO " + schema);
            } catch (SQLException e) {
                connection.close();
                throw e;
            }
        }

        return connection;
    }

    public static String getProperty(String key) {
        return PROPERTIES.getProperty(key);
    }

    private static Properties loadProperties() {
        Properties properties = new Properties();
        try (InputStream input = DatabaseConfig.class.getResourceAsStream(PROPERTIES_FILE)) {
            if (input == null) {
                throw new IllegalStateException("No se encontró " + PROPERTIES_FILE + " en los recursos");
            }
            properties.load(input);
        } catch (IOException e) {
            throw new IllegalStateException("No se pudo leer " + PROPERTIES_FILE, e);
        }
        return properties;
    }

    private static String required(String key) {
        String value = PROPERTIES.getProperty(key);
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("Falta la propiedad " + key + " en " + PROPERTIES_FILE);
        }
        return value.trim();
    }
}
