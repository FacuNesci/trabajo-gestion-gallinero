package com.gallinero.config;

import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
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
        ConfiguracionBD config = resolverConfiguracion();
        String url = "jdbc:postgresql://" + config.host + ":" + config.puerto + "/" + config.nombre;
        if (config.sslmode != null && !config.sslmode.isBlank()) {
            url = url + "?sslmode=" + config.sslmode;
        }

        Connection connection = DriverManager.getConnection(url, config.usuario, config.password);
        String schema = config.schema;

        if (schema != null && !schema.isBlank()) {
            if (!schema.matches("[A-Za-z_][A-Za-z0-9_]*")) {
                connection.close();
                throw new SQLException("Nombre de esquema inválido: " + schema);
            }
            try (Statement statement = connection.createStatement()) {
                statement.execute("SET search_path TO " + schema + ", public");
            } catch (SQLException e) {
                connection.close();
                throw e;
            }
        }

        return connection;
    }

    public static String getProperty(String key) {
        String valor = System.getenv(nombreVariable(key));
        if (valor != null && !valor.isBlank()) {
            return valor.trim();
        }
        return PROPERTIES.getProperty(key);
    }

    private static ConfiguracionBD resolverConfiguracion() {
        String databaseUrl = System.getenv("DATABASE_URL");
        if (databaseUrl != null && !databaseUrl.isBlank()) {
            return desdeDatabaseUrl(databaseUrl.trim());
        }

        ConfiguracionBD config = new ConfiguracionBD();
        config.host = required("db.host");
        config.puerto = required("db.port");
        config.nombre = required("db.name");
        config.usuario = required("db.user");
        config.password = required("db.password");
        config.schema = getProperty("db.schema");
        config.sslmode = resolverSslMode(config.host, null);
        return config;
    }

    private static ConfiguracionBD desdeDatabaseUrl(String databaseUrl) {
        URI uri;
        try {
            uri = new URI(databaseUrl);
        } catch (URISyntaxException e) {
            throw new IllegalStateException("DATABASE_URL no es una URL válida", e);
        }
        String esquemaUrl = uri.getScheme();
        if (!"postgresql".equalsIgnoreCase(esquemaUrl) && !"postgres".equalsIgnoreCase(esquemaUrl)) {
            throw new IllegalStateException("DATABASE_URL debe usar el esquema postgresql");
        }
        String userInfo = uri.getUserInfo();
        if (userInfo == null || !userInfo.contains(":")) {
            throw new IllegalStateException("DATABASE_URL debe incluir usuario y contraseña");
        }
        int separador = userInfo.indexOf(':');
        String host = uri.getHost();
        int puerto = uri.getPort();
        String ruta = uri.getPath();
        if (host == null || host.isBlank() || puerto <= 0 || ruta == null || ruta.length() < 2) {
            throw new IllegalStateException("DATABASE_URL debe incluir host, puerto y nombre de base de datos");
        }

        ConfiguracionBD config = new ConfiguracionBD();
        config.host = host;
        config.puerto = String.valueOf(puerto);
        config.nombre = ruta.substring(1);
        config.usuario = URLDecoder.decode(userInfo.substring(0, separador), StandardCharsets.UTF_8);
        config.password = URLDecoder.decode(userInfo.substring(separador + 1), StandardCharsets.UTF_8);
        config.schema = resolverSchema(uri.getQuery());
        config.sslmode = resolverSslMode(host, uri.getQuery());
        return config;
    }

    private static String resolverSchema(String query) {
        String schema = extraerParametroQuery(query, "currentSchema");
        if (schema != null && !schema.isBlank()) {
            return schema.trim();
        }
        return getProperty("db.schema");
    }

    private static String resolverSslMode(String host, String query) {
        String modo = extraerParametroQuery(query, "sslmode");
        if (modo != null && !modo.isBlank()) {
            return modo.trim();
        }
        modo = System.getenv("DB_SSLMODE");
        if (modo != null && !modo.isBlank()) {
            return modo.trim();
        }
        modo = System.getenv("PGSSLMODE");
        if (modo != null && !modo.isBlank()) {
            return modo.trim();
        }
        modo = getProperty("db.sslmode");
        if (modo != null && !modo.isBlank()) {
            return modo.trim();
        }
        if (host != null && host.toLowerCase().endsWith(".neon.tech")) {
            return "require";
        }
        return null;
    }

    private static String extraerParametroQuery(String query, String nombre) {
        if (query == null || query.trim().isEmpty()) {
            return null;
        }
        String[] pares = query.split("&");
        for (String par : pares) {
            int idx = par.indexOf('=');
            if (idx > 0) {
                String clave = URLDecoder.decode(par.substring(0, idx), StandardCharsets.UTF_8);
                if (nombre.equals(clave)) {
                    return URLDecoder.decode(par.substring(idx + 1), StandardCharsets.UTF_8);
                }
            }
        }
        return null;
    }

    private static Properties loadProperties() {
        Properties properties = new Properties();
        try (InputStream input = DatabaseConfig.class.getResourceAsStream(PROPERTIES_FILE)) {
            if (input == null) {
                return properties;
            }
            properties.load(input);
        } catch (IOException e) {
            throw new IllegalStateException("No se pudo leer " + PROPERTIES_FILE, e);
        }
        return properties;
    }

    private static String required(String key) {
        String value = getProperty(key);
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("Falta la propiedad " + key
                    + " o la variable de entorno " + nombreVariable(key));
        }
        return value.trim();
    }

    private static String nombreVariable(String key) {
        if (key.startsWith("db.")) {
            return "DB_" + key.substring(3).toUpperCase();
        }
        return "DB_" + key.toUpperCase().replace(".", "_");
    }

    private static final class ConfiguracionBD {
        private String host;
        private String puerto;
        private String nombre;
        private String usuario;
        private String password;
        private String schema;
        private String sslmode;
    }
}