package com.pos.puntoventaocr.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Centraliza la configuración y la conexión con MySQL.
 *
 * Los valores se leen desde variables de entorno para evitar publicar secretos
 * en el repositorio. Los valores predeterminados están pensados para desarrollo
 * local y nunca incluyen una contraseña.
 */
public final class DatabaseConnection {

    private static final String HOST = getEnvironmentValue("DB_HOST", "localhost");
    private static final String PORT = getEnvironmentValue("DB_PORT", "3306");
    private static final String DATABASE = getEnvironmentValue("DB_NAME", "punto_venta");
    private static final String USER = getEnvironmentValue("DB_USER", "root");
    private static final String PASSWORD = getEnvironmentValue("DB_PASSWORD", "");
    private static final String URL = getEnvironmentValue(
            "DB_URL",
            "jdbc:mysql://" + HOST + ":" + PORT + "/" + DATABASE
                    + "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC"
    );

    private static Connection connection;

    private DatabaseConnection() {
        // Esta clase solamente expone métodos estáticos.
    }

    public static Connection getConnection() {
        try {
            if (connection == null || connection.isClosed()) {
                Class.forName("com.mysql.cj.jdbc.Driver");
                connection = DriverManager.getConnection(URL, USER, PASSWORD);
            }
            return connection;
        } catch (ClassNotFoundException e) {
            System.err.println("No se encontró el controlador de MySQL. Verifica las dependencias de Maven.");
        } catch (SQLException e) {
            System.err.println("No fue posible conectar con MySQL en " + HOST + ":" + PORT + "/" + DATABASE + ".");
            System.err.println("Revisa que el servicio esté activo y que las variables DB_* sean correctas.");
            System.err.println("Detalle: " + e.getMessage());
        }
        return null;
    }

    public static void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                connection = null;
            }
        } catch (SQLException e) {
            System.err.println("No se pudo cerrar la conexión: " + e.getMessage());
        }
    }

    public static boolean testConnection() {
        try {
            Connection currentConnection = getConnection();
            if (currentConnection != null && !currentConnection.isClosed()) {
                currentConnection.createStatement().executeQuery("SELECT 1").close();
                return true;
            }
        } catch (SQLException e) {
            System.err.println("La prueba de conexión falló: " + e.getMessage());
        }
        return false;
    }

    public static String getConnectionInfo() {
        return "Host: " + HOST + ":" + PORT + " | DB: " + DATABASE + " | Usuario: " + USER;
    }

    public static String getHost() {
        return HOST;
    }

    public static String getPort() {
        return PORT;
    }

    public static String getDatabase() {
        return DATABASE;
    }

    public static String getUser() {
        return USER;
    }

    public static String getPassword() {
        return PASSWORD;
    }

    private static String getEnvironmentValue(String name, String defaultValue) {
        String value = System.getenv(name);
        return value == null || value.isBlank() ? defaultValue : value.trim();
    }
}
