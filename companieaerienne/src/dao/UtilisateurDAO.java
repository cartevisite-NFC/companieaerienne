package src.dao;

import src.database.DatabaseConnection;
import src.models.*;
import src.models.Utilisateur;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UtilisateurDAO {

    /**
     * Authentifier un utilisateur
     */
    public Utilisateur authentifier(String nomUtilisateur, String motDePasse) throws SQLException {
        String sql = "SELECT * FROM Utilisateur WHERE nom_utilisateur = ? AND mot_de_passe = ?";

        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, nomUtilisateur);
            pstmt.setString(2, motDePasse); // TODO: Hash en production

            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                Utilisateur user = extraireUtilisateur(rs);

                if (!user.peutSeConnecter()) {
                    throw new SQLException("Compte " + user.getStatut().getLibelle().toLowerCase());
                }

                mettreAJourConnexion(user.getIdUtilisateur());
                user.enregistrerConnexion();

                System.out.println("✓ Authentification réussie: "
                        + user.getNomComplet() + " (" + user.getRole().getLibelle() + ")");
                return user;
            }
        } catch (SQLException e) {
            System.err.println("✗ Erreur d'authentification: " + e.getMessage());
            throw e;
        }

        return null;
    }

    /**
     * Inscrire un nouvel utilisateur (CLIENT seulement)
     */
    public boolean inscrire(Utilisateur utilisateur) throws SQLException {
        if (!utilisateur.valider()) {
            throw new IllegalArgumentException("Données utilisateur invalides");
        }

        if (nomUtilisateurExiste(utilisateur.getNomUtilisateur())) {
            throw new SQLException("Ce nom d'utilisateur existe déjà");
        }

        if (emailExiste(utilisateur.getEmail())) {
            throw new SQLException("Cet email est déjà utilisé");
        }

        String sql = "INSERT INTO Utilisateur (nom_utilisateur, mot_de_passe, nom, prenom, "
                + "email, telephone, role, statut) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setString(1, utilisateur.getNomUtilisateur());
            pstmt.setString(2, utilisateur.getMotDePasse());
            pstmt.setString(3, utilisateur.getNom());
            pstmt.setString(4, utilisateur.getPrenom());
            pstmt.setString(5, utilisateur.getEmail());
            pstmt.setString(6, utilisateur.getTelephone());
            pstmt.setString(7, utilisateur.getRole().name()); // <-- CORRIGÉ
            pstmt.setString(8, utilisateur.getStatut().name());

            int rowsAffected = pstmt.executeUpdate();

            if (rowsAffected > 0) {
                ResultSet keys = pstmt.getGeneratedKeys();
                if (keys.next())
                    utilisateur.setIdUtilisateur(keys.getInt(1));

                enregistrerHistorique(utilisateur.getIdUtilisateur(), "INSCRIPTION", "Création de compte");
                return true;
            }

        } catch (SQLException e) {
            System.err.println("✗ Erreur inscription: " + e.getMessage());
            throw e;
        }

        return false;
    }

    /**
     * Chercher par ID
     */
    public Utilisateur chercher(Integer id) throws SQLException {
        String sql = "SELECT * FROM Utilisateur WHERE id_utilisateur = ?";

        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next())
                return extraireUtilisateur(rs);
        }
        return null;
    }

    /**
     * Chercher par nom utilisateur
     */
    public Utilisateur chercherParNom(String nomUtilisateur) throws SQLException {
        String sql = "SELECT * FROM Utilisateur WHERE nom_utilisateur = ?";

        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, nomUtilisateur);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next())
                return extraireUtilisateur(rs);
        }
        return null;
    }

    /**
     * Lister tous
     */
    public List<Utilisateur> listerTous() throws SQLException {
        List<Utilisateur> utilisateurs = new ArrayList<>();
        String sql = "SELECT * FROM Utilisateur ORDER BY role, nom, prenom";

        try (Connection conn = DatabaseConnection.getConnection();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next())
                utilisateurs.add(extraireUtilisateur(rs));
        }
        return utilisateurs;
    }

    /**
     * Lister par rôle
     */
    public List<Utilisateur> listerParRole(Role role) throws SQLException { // <-- CORRIGÉ
        List<Utilisateur> utilisateurs = new ArrayList<>();
        String sql = "SELECT * FROM Utilisateur WHERE role = ? ORDER BY nom, prenom";

        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, role.name());
            ResultSet rs = pstmt.executeQuery();

            while (rs.next())
                utilisateurs.add(extraireUtilisateur(rs));
        }
        return utilisateurs;
    }

    /**
     * Modifier
     */
    public boolean modifier(Utilisateur utilisateur) throws SQLException {
        if (utilisateur.getIdUtilisateur() == null)
            throw new IllegalArgumentException("ID utilisateur requis");

        String sql = "UPDATE Utilisateur SET nom=?, prenom=?, email=?, telephone=?, statut=? "
                + "WHERE id_utilisateur=?";

        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, utilisateur.getNom());
            pstmt.setString(2, utilisateur.getPrenom());
            pstmt.setString(3, utilisateur.getEmail());
            pstmt.setString(4, utilisateur.getTelephone());
            pstmt.setString(5, utilisateur.getStatut().name());
            pstmt.setInt(6, utilisateur.getIdUtilisateur());

            if (pstmt.executeUpdate() > 0) {
                enregistrerHistorique(utilisateur.getIdUtilisateur(), "MODIFICATION", "Mise à jour profil");
                return true;
            }
        }
        return false;
    }

    /**
     * Changer mot de passe
     */
    public boolean changerMotDePasse(Integer idUtilisateur, String ancienMdp, String nouveauMdp) throws SQLException {
        Utilisateur user = chercher(idUtilisateur);

        if (user == null || !user.verifierMotDePasse(ancienMdp)) {
            throw new SQLException("Ancien mot de passe incorrect");
        }

        if (nouveauMdp.length() < 6) {
            throw new IllegalArgumentException("Mot de passe trop court");
        }

        String sql = "UPDATE Utilisateur SET mot_de_passe = ? WHERE id_utilisateur = ?";

        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, nouveauMdp);
            pstmt.setInt(2, idUtilisateur);

            if (pstmt.executeUpdate() > 0) {
                enregistrerHistorique(idUtilisateur, "CHANGEMENT_MDP", "Modification mot de passe");
                return true;
            }
        }
        return false;
    }

    /**
     * Suspendre / activer
     */
    public boolean changerStatut(Integer idUtilisateur, StatutUtilisateur statut) throws SQLException {
        String sql = "UPDATE Utilisateur SET statut=? WHERE id_utilisateur=?";

        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, statut.name());
            pstmt.setInt(2, idUtilisateur);

            if (pstmt.executeUpdate() > 0) {
                enregistrerHistorique(idUtilisateur, "CHANGEMENT_STATUT", statut.getLibelle());
                return true;
            }
        }
        return false;
    }

    /**
     * Supprimer
     */
    public boolean supprimer(Integer id) throws SQLException {
        String sql = "DELETE FROM Utilisateur WHERE id_utilisateur = ?";

        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, id);
            return pstmt.executeUpdate() > 0;
        }
    }

    // ====== PRIVATE ======

    private boolean nomUtilisateurExiste(String nom) throws SQLException {
        String sql = "SELECT COUNT(*) FROM Utilisateur WHERE nom_utilisateur=?";

        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, nom);
            ResultSet rs = pstmt.executeQuery();
            return rs.next() && rs.getInt(1) > 0;
        }
    }

    private boolean emailExiste(String email) throws SQLException {
        String sql = "SELECT COUNT(*) FROM Utilisateur WHERE email=?";

        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, email);
            ResultSet rs = pstmt.executeQuery();
            return rs.next() && rs.getInt(1) > 0;
        }
    }

    private void mettreAJourConnexion(Integer id) throws SQLException {
        String sql = "UPDATE Utilisateur SET derniere_connexion=CURRENT_TIMESTAMP WHERE id_utilisateur=?";

        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, id);
            pstmt.executeUpdate();
        }
    }

    private void enregistrerHistorique(Integer id, String action, String details) {
        String sql = "INSERT INTO Historique (id_utilisateur, action, details) VALUES (?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, id);
            pstmt.setString(2, action);
            pstmt.setString(3, details);
            pstmt.executeUpdate();

        } catch (SQLException ignored) {
            System.err.println("⚠ Impossible d'enregistrer historique");
        }
    }

    private Utilisateur extraireUtilisateur(ResultSet rs) throws SQLException {
        return new Utilisateur(
                rs.getInt("id_utilisateur"),
                rs.getString("nom_utilisateur"),
                rs.getString("mot_de_passe"),
                rs.getString("nom"),
                rs.getString("prenom"),
                rs.getString("email"),
                rs.getString("telephone"),
                Role.valueOf(rs.getString("role")), // <-- CORRIGÉ
                StatutUtilisateur.valueOf(rs.getString("statut")),
                rs.getTimestamp("date_creation").toLocalDateTime(),
                rs.getTimestamp("derniere_connexion") != null ? rs.getTimestamp("derniere_connexion").toLocalDateTime()
                        : null);
    }
}
