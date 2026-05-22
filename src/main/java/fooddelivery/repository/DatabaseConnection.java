package fooddelivery.repository;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.*;

/**
 * Singleton pentru conexiunea la baza de date H2.
 * Initializeaza schema la prima conectare.
 */
public class DatabaseConnection {
    private static DatabaseConnection instance;
    private Connection connection;

    private static final String URL = "jdbc:h2:./fooddelivery_db;DB_CLOSE_ON_EXIT=TRUE";
    private static final String USER = "sa";
    private static final String PASSWORD = "";

    private DatabaseConnection() {
        try {
            connection = DriverManager.getConnection(URL, USER, PASSWORD);
            initializeSchema();
            System.out.println("[DB] Conexiune la baza de date stabilita cu succes.");
        } catch (SQLException e) {
            throw new RuntimeException("Eroare la conectarea la baza de date: " + e.getMessage(), e);
        }
    }

    public static synchronized DatabaseConnection getInstance() {
        if (instance == null) {
            instance = new DatabaseConnection();
        }
        return instance;
    }

    public Connection getConnection() {
        return connection;
    }

    private void initializeSchema() {
        try {
            InputStream is = getClass().getClassLoader().getResourceAsStream("schema.sql");
            if (is == null) {
                throw new RuntimeException("Nu s-a gasit fisierul schema.sql");
            }
            String schema = new String(is.readAllBytes(), StandardCharsets.UTF_8);
            Statement stmt = connection.createStatement();
            for (String sql : schema.split(";")) {
                sql = sql.trim();
                if (!sql.isEmpty()) {
                    stmt.execute(sql);
                }
            }
            stmt.close();
        } catch (Exception e) {
            throw new RuntimeException("Eroare la initializarea schemei: " + e.getMessage(), e);
        }
    }

    public void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                System.out.println("[DB] Conexiune inchisa.");
            }
        } catch (SQLException e) {
            System.err.println("Eroare la inchiderea conexiunii: " + e.getMessage());
        }
    }
}
