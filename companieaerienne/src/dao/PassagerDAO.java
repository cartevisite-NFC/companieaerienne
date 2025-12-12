package src.dao;

import src.database.DatabaseConnection;
import src.models.*;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class PassagerDAO {

    /**
     * Chercher un passager par ID
     */
    public Passager chercher(Integer id) throws SQLException {
        String sql = "SELECT * FROM Passager WHERE id_passager = ?";

        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return extrairePassager(rs);
            }
        } catch (SQLException e) {
            System.err.println("Erreur lors de la recherche du passager: " + e.getMessage());
            throw e;
        }
        return null;
    }

    /**
     * Chercher un passager par numéro de passeport
     */
    public Passager chercherParPasseport(String numPasseport) throws SQLException {
        String sql = "SELECT * FROM Passager WHERE num_passeport = ?";

        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, numPasseport);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return extrairePassager(rs);
            }
        } catch (SQLException e) {
            System.err.println("Erreur lors de la recherche du passager: " + e.getMessage());
            throw e;
        }
        return null;
    }

    /**
     * Ajouter un nouveau passager
     */
    public boolean ajouter(Passager passager) throws SQLException {
        if (!passager.valider()) {
            throw new IllegalArgumentException("Données du passager invalides");
        }

        String sql = "INSERT INTO Passager (nom, prenom, date_naissance, num_passeport, " +
                "nationalite, type_passager, genre, email, telephone) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setString(1, passager.getNom());
            pstmt.setString(2, passager.getPrenom());
            pstmt.setDate(3, Date.valueOf(passager.getDateNaissance()));
            pstmt.setString(4, passager.getNumPasseport());
            pstmt.setString(5, passager.getNationalite().name());
            pstmt.setString(6, passager.getTypePassager().name());
            pstmt.setString(7, passager.getGenre().name());
            pstmt.setString(8, passager.getEmail());
            pstmt.setString(9, passager.getTelephone());

            int rowsAffected = pstmt.executeUpdate();

            if (rowsAffected > 0) {
                ResultSet generatedKeys = pstmt.getGeneratedKeys();
                if (generatedKeys.next()) {
                    passager.setIdPassager(generatedKeys.getInt(1));
                }
                System.out.println("✓ Passager ajouté avec succès (ID: " + passager.getIdPassager() + ")");
                return true;
            }
        } catch (SQLException e) {
            System.err.println("✗ Erreur lors de l'ajout du passager: " + e.getMessage());
            throw e;
        }
        return false;
    }

    /**
     * Modifier un passager existant
     */
    public boolean modifier(Passager passager) throws SQLException {
        if (passager.getIdPassager() == null) {
            throw new IllegalArgumentException("L'ID du passager ne peut pas être null");
        }
        if (!passager.valider()) {
            throw new IllegalArgumentException("Données du passager invalides");
        }

        String sql = "UPDATE Passager SET nom = ?, prenom = ?, date_naissance = ?, " +
                "num_passeport = ?, nationalite = ?, type_passager = ?, genre = ?, " +
                "email = ?, telephone = ? WHERE id_passager = ?";

        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, passager.getNom());
            pstmt.setString(2, passager.getPrenom());
            pstmt.setDate(3, Date.valueOf(passager.getDateNaissance()));
            pstmt.setString(4, passager.getNumPasseport());
            pstmt.setString(5, passager.getNationalite().name());
            pstmt.setString(6, passager.getTypePassager().name());
            pstmt.setString(7, passager.getGenre().name());
            pstmt.setString(8, passager.getEmail());
            pstmt.setString(9, passager.getTelephone());
            pstmt.setInt(10, passager.getIdPassager());

            int rowsAffected = pstmt.executeUpdate();

            if (rowsAffected > 0) {
                System.out.println("✓ Passager modifié avec succès");
                return true;
            }
        } catch (SQLException e) {
            System.err.println("✗ Erreur lors de la modification du passager: " + e.getMessage());
            throw e;
        }
        return false;
    }

    /**
     * Supprimer un passager
     */
    public boolean supprimer(Integer id) throws SQLException {
        String sql = "DELETE FROM Passager WHERE id_passager = ?";

        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, id);
            int rowsAffected = pstmt.executeUpdate();

            if (rowsAffected > 0) {
                System.out.println("✓ Passager supprimé avec succès");
                return true;
            }
        } catch (SQLException e) {
            System.err.println("✗ Erreur lors de la suppression du passager: " + e.getMessage());
            throw e;
        }
        return false;
    }

    /**
     * Lister tous les passagers
     */
    public List<Passager> listerTous() throws SQLException {
        List<Passager> passagers = new ArrayList<>();
        String sql = "SELECT * FROM Passager ORDER BY nom, prenom";

        try (Connection conn = DatabaseConnection.getConnection();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                passagers.add(extrairePassager(rs));
            }
        } catch (SQLException e) {
            System.err.println("✗ Erreur lors de la liste des passagers: " + e.getMessage());
            throw e;
        }
        return passagers;
    }

    /**
     * Rechercher des passagers par nom ou prénom
     */
    public List<Passager> rechercher(String critere) throws SQLException {
        List<Passager> passagers = new ArrayList<>();
        String sql = "SELECT * FROM Passager WHERE LOWER(nom) LIKE ? OR LOWER(prenom) LIKE ? " +
                "ORDER BY nom, prenom";

        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {

            String pattern = "%" + critere.toLowerCase() + "%";
            pstmt.setString(1, pattern);
            pstmt.setString(2, pattern);

            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                passagers.add(extrairePassager(rs));
            }
        } catch (SQLException e) {
            System.err.println("✗ Erreur lors de la recherche: " + e.getMessage());
            throw e;
        }
        return passagers;
    }

    /**
     * Méthode utilitaire pour extraire un passager du ResultSet
     */
    private Passager extrairePassager(ResultSet rs) throws SQLException {
        return new Passager(
                rs.getInt("id_passager"),
                rs.getString("nom"),
                rs.getString("prenom"),
                rs.getDate("date_naissance").toLocalDate(),
                rs.getString("num_passeport"),
                Nationalite.valueOf(rs.getString("nationalite")),
                TypePassager.valueOf(rs.getString("type_passager")),
                Genre.valueOf(rs.getString("genre")),
                rs.getString("email"),
                rs.getString("telephone"));
    }
}