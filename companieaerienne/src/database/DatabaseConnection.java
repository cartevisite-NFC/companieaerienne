package src.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {
    private static final String URL = "jdbc:postgresql://localhost:5432/CompagnieAerienne";
    private static final String USER = "postgres";
    private static final String PASSWORD = "1234"; // À modifier

    private static Connection connection = null;

    // Constructeur privé pour empêcher l'instanciation
    private DatabaseConnection() {
    }

    /**
     * Obtenir une connexion à la base de données (Singleton)
     */
    public static Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            try {
                // Charger le driver JDBC PostgreSQL
                Class.forName("org.postgresql.Driver");
                connection = DriverManager.getConnection(URL, USER, PASSWORD);
                System.out.println("✓ Connexion à la base de données établie avec succès");
            } catch (ClassNotFoundException e) {
                System.err.println("✗ Driver PostgreSQL introuvable");
                throw new SQLException("Driver PostgreSQL introuvable", e);
            } catch (SQLException e) {
                System.err.println("✗ Erreur de connexion à la base de données");
                throw e;
            }
        }
        return connection;
    }

    /**
     * Fermer la connexion
     */
    public static void closeConnection() {
        if (connection != null) {
            try {
                connection.close();
                System.out.println("✓ Connexion fermée");
            } catch (SQLException e) {
                System.err.println("✗ Erreur lors de la fermeture de la connexion");
                e.printStackTrace();
            }
        }
    }

    /**
     * Tester la connexion
     */
    public static boolean testConnection() {
        try {
            Connection conn = getConnection();
            return conn != null && !conn.isClosed();
        } catch (SQLException e) {
            return false;
        }
    }
}