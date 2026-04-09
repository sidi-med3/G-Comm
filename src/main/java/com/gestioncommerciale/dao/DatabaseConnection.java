package com.gestioncommerciale.dao;
import com.gestioncommerciale.config.DatabaseConfig;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {
    private static Connection connection = null;
    public static Connection getConnection() {
        try {
            if (connection == null || connection.isClosed()) {
                 connection = DriverManager.getConnection(DatabaseConfig.DB_URL);
                connection.createStatement().execute("PRAGMA foreign_keys = ON");
                System.out.println("✅ Nouvelle connexion SQLite établie.");
            }
        } catch (SQLException e) {
          System.err.println("❌ Erreur connexion : " + e.getMessage());

        }
        return connection;
    }
    public static void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                connection = null;
                System.out.println("🔒 Connexion fermée.");
            }
        } catch (SQLException e) {
            System.err.println("❌ Erreur fermeture : " + e.getMessage());
        }
    }

    
}
