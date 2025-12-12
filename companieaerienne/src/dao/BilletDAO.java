package src.dao;

import src.database.DatabaseConnection;
import src.models.*;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class BilletDAO {

    /**
     * Chercher un billet par numéro
     */
    public Billet chercher(Integer numBillet) throws SQLException {
        String sql = "SELECT * FROM Billet WHERE num_billet = ?";

        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, numBillet);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return extraireBillet(rs);
            }
        } catch (SQLException e) {
            System.err.println("Erreur lors de la recherche du billet: " + e.getMessage());
            throw e;
        }
        return null;
    }

    /**
     * Ajouter un nouveau billet
     */
    public boolean ajouter(Billet billet) throws SQLException {
        if (!billet.valider()) {
            throw new IllegalArgumentException("Données du billet invalides");
        }

        String sql = "INSERT INTO Billet (id_passager, classe, tarif, statut, " +
                "date_emission, num_vol, num_siege) VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setInt(1, billet.getIdPassager());
            pstmt.setString(2, billet.getClasse().name());
            pstmt.setDouble(3, billet.getTarif());
            pstmt.setString(4, billet.getStatut().name());
            pstmt.setDate(5, Date.valueOf(billet.getDateEmission()));
            pstmt.setString(6, billet.getNumVol());
            pstmt.setString(7, billet.getNumSiege());

            int rowsAffected = pstmt.executeUpdate();

            if (rowsAffected > 0) {
                ResultSet generatedKeys = pstmt.getGeneratedKeys();
                if (generatedKeys.next()) {
                    billet.setNumBillet(generatedKeys.getInt(1));
                }
                System.out.println("✓ Billet ajouté avec succès (Num: " + billet.getNumBillet() + ")");
                return true;
            }
        } catch (SQLException e) {
            System.err.println("✗ Erreur lors de l'ajout du billet: " + e.getMessage());
            throw e;
        }
        return false;
    }

    /**
     * Modifier un billet existant
     */
    public boolean modifier(Billet billet) throws SQLException {
        if (billet.getNumBillet() == null) {
            throw new IllegalArgumentException("Le numéro du billet ne peut pas être null");
        }
        if (!billet.valider()) {
            throw new IllegalArgumentException("Données du billet invalides");
        }

        String sql = "UPDATE Billet SET id_passager = ?, classe = ?, tarif = ?, " +
                "statut = ?, date_emission = ?, num_vol = ?, num_siege = ? " +
                "WHERE num_billet = ?";

        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, billet.getIdPassager());
            pstmt.setString(2, billet.getClasse().name());
            pstmt.setDouble(3, billet.getTarif());
            pstmt.setString(4, billet.getStatut().name());
            pstmt.setDate(5, Date.valueOf(billet.getDateEmission()));
            pstmt.setString(6, billet.getNumVol());
            pstmt.setString(7, billet.getNumSiege());
            pstmt.setInt(8, billet.getNumBillet());

            int rowsAffected = pstmt.executeUpdate();

            if (rowsAffected > 0) {
                System.out.println("✓ Billet modifié avec succès");
                return true;
            }
        } catch (SQLException e) {
            System.err.println("✗ Erreur lors de la modification du billet: " + e.getMessage());
            throw e;
        }
        return false;
    }

    /**
     * Supprimer un billet
     */
    public boolean supprimer(Integer numBillet) throws SQLException {
        String sql = "DELETE FROM Billet WHERE num_billet = ?";

        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, numBillet);
            int rowsAffected = pstmt.executeUpdate();

            if (rowsAffected > 0) {
                System.out.println("✓ Billet supprimé avec succès");
                return true;
            }
        } catch (SQLException e) {
            System.err.println("✗ Erreur lors de la suppression du billet: " + e.getMessage());
            throw e;
        }
        return false;
    }

    /**
     * Lister tous les billets
     */
    public List<Billet> listerTous() throws SQLException {
        List<Billet> billets = new ArrayList<>();
        String sql = "SELECT * FROM Billet ORDER BY date_emission DESC";

        try (Connection conn = DatabaseConnection.getConnection();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                billets.add(extraireBillet(rs));
            }
        } catch (SQLException e) {
            System.err.println("✗ Erreur lors de la liste des billets: " + e.getMessage());
            throw e;
        }
        return billets;
    }

    /**
     * Lister les billets d'un passager
     */
    public List<Billet> listerParPassager(Integer idPassager) throws SQLException {
        List<Billet> billets = new ArrayList<>();
        String sql = "SELECT * FROM Billet WHERE id_passager = ? ORDER BY date_emission DESC";

        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, idPassager);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                billets.add(extraireBillet(rs));
            }
        } catch (SQLException e) {
            System.err.println("✗ Erreur lors de la liste des billets: " + e.getMessage());
            throw e;
        }
        return billets;
    }

    /**
     * Rechercher des billets par numéro de vol
     */
    public List<Billet> rechercherParVol(String numVol) throws SQLException {
        List<Billet> billets = new ArrayList<>();
        String sql = "SELECT * FROM Billet WHERE num_vol LIKE ? ORDER BY num_siege";

        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, "%" + numVol + "%");
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                billets.add(extraireBillet(rs));
            }
        } catch (SQLException e) {
            System.err.println("✗ Erreur lors de la recherche: " + e.getMessage());
            throw e;
        }
        return billets;
    }

    /**
     * Vérifier si un siège est disponible
     */
    public boolean siegeDisponible(String numVol, String numSiege) throws SQLException {
        String sql = "SELECT COUNT(*) FROM Billet WHERE num_vol = ? AND num_siege = ? " +
                "AND statut != 'ANNULE'";

        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, numVol);
            pstmt.setString(2, numSiege);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return rs.getInt(1) == 0;
            }
        } catch (SQLException e) {
            System.err.println("✗ Erreur lors de la vérification du siège: " + e.getMessage());
            throw e;
        }
        return false;
    }

    /**
     * Méthode utilitaire pour extraire un billet du ResultSet
     */
    private Billet extraireBillet(ResultSet rs) throws SQLException {
        return new Billet(
                rs.getInt("num_billet"),
                rs.getInt("id_passager"),
                ClasseBillet.valueOf(rs.getString("classe")),
                rs.getDouble("tarif"),
                StatutBillet.valueOf(rs.getString("statut")),
                rs.getDate("date_emission").toLocalDate(),
                rs.getString("num_vol"),
                rs.getString("num_siege"));
    }
}