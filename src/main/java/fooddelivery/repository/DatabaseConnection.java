package fooddelivery.repository;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.*;

/**
 * Singleton pentru conexiunea la baza de date MySQL (Docker).
 * Initializeaza schema la prima conectare.
 */
public class DatabaseConnection {
    private static DatabaseConnection instance;
    private Connection connection;

    private static final String URL = "jdbc:mysql://localhost:3306/fooddelivery?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    private static final String USER = "fooduser";
    private static final String PASSWORD = "foodpass";

    private DatabaseConnection() {
        int maxRetries = 10;
        for (int i = 1; i <= maxRetries; i++) {
            try {
                connection = DriverManager.getConnection(URL, USER, PASSWORD);
                initializeSchema();
                System.out.println("conexiunea la MySQL stabilita cu succes");
                return;
            } catch (SQLException e) {
                if (i == maxRetries) {
                    throw new RuntimeException(
                            "nu s-a putut conecta la MySQL dupa " + maxRetries + " incercari: " + e.getMessage(), e);
                }
                System.out.println("asteptare MySQL... (" + i + "/" + maxRetries + ")");
                try {
                    Thread.sleep(2000);
                } catch (InterruptedException ignored) {
                }
            }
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
                throw new RuntimeException("nu s-a gasit fisierul schema.sql");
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
            throw new RuntimeException("eroare la initializarea schemei: " + e.getMessage(), e);
        }
    }

    public void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                System.out.println("conexiunea la MySQL a fost inchisa");
            }
        } catch (SQLException e) {
            System.err.println("eroare la inchiderea conexiunii " + e.getMessage());
        }
    }
}
