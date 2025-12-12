package src.test;

import src.dao.PassagerDAO;
import src.dao.BilletDAO;

import src.models.Passager;
import src.models.Genre;
import src.models.Nationalite;
import src.models.TypePassager;
import src.models.ClasseBillet;
import src.models.StatutBillet;
import src.models.Billet;

import src.database.DatabaseConnection;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class TestGestionCompagnieAerienne {

    public static void main(String[] args) {
        System.out.println("═══════════════════════════════════════════════════════");
        System.out.println("   TEST - SYSTÈME GESTION COMPAGNIE AÉRIENNE");
        System.out.println("═══════════════════════════════════════════════════════\n");

        try {
            // Test de connexion
            testConnexion();

            // Test des passagers
            testPassagers();

            // Test des billets
            testBillets();
            System.out.println("\n✓ Tous les tests sont terminés avec succès!");

        } catch (Exception e) {
            System.err.println("\n✗ Erreur lors des tests: " + e.getMessage());
            e.printStackTrace();
        } finally {
            DatabaseConnection.closeConnection();
        }
    }

    private static void testConnexion() {
        System.out.println("1. TEST DE CONNEXION À LA BASE DE DONNÉES");
        System.out.println("─────────────────────────────────────────────────────");

        try {
            if (DatabaseConnection.testConnection()) {
                System.out.println("✓ Connexion à la base de données réussie");
            } else {
                System.out.println("✗ Échec de la connexion");
            }
        } catch (Exception e) {
            System.err.println("✗ Erreur de connexion: " + e.getMessage());
        }
        System.out.println();
    }

    private static void testPassagers() throws SQLException {
        System.out.println("2. TEST DES OPÉRATIONS SUR LES PASSAGERS");
        System.out.println("─────────────────────────────────────────────────────");

        PassagerDAO passagerDAO = new PassagerDAO();

        // Test 1: Ajouter des passagers
        System.out.println("\n→ Test 1: Ajout de passagers");

        Passager p1 = new Passager(
                "ALAMI",
                "Mohammed",
                LocalDate.of(1990, 5, 15),
                "MA123456",
                Nationalite.MAROCAINE,
                TypePassager.ADULTE,
                Genre.MASCULIN,
                "m.alami@email.com",
                "+212612345678");

        Passager p2 = new Passager(
                "BENALI",
                "Fatima",
                LocalDate.of(1995, 8, 22),
                "MA789012",
                Nationalite.MAROCAINE,
                TypePassager.ADULTE,
                Genre.FEMININ,
                "f.benali@email.com",
                "+212623456789");

        Passager p3 = new Passager(
                "MARTIN",
                "Jean",
                LocalDate.of(2010, 3, 10),
                "FR456789",
                Nationalite.FRANCAISE,
                TypePassager.ENFANT,
                Genre.MASCULIN,
                "j.martin@email.com",
                "+33612345678");

        if (passagerDAO.ajouter(p1)) {
            System.out.println("  ✓ Passager 1 ajouté: " + p1.getNomComplet() + " (ID: " + p1.getIdPassager() + ")");
        }

        if (passagerDAO.ajouter(p2)) {
            System.out.println("  ✓ Passager 2 ajouté: " + p2.getNomComplet() + " (ID: " + p2.getIdPassager() + ")");
        }

        if (passagerDAO.ajouter(p3)) {
            System.out.println("  ✓ Passager 3 ajouté: " + p3.getNomComplet() + " (ID: " + p3.getIdPassager() + ")");
        }

        // Test 2: Chercher un passager
        System.out.println("\n→ Test 2: Recherche de passager par ID");
        Passager trouve = passagerDAO.chercher(p1.getIdPassager());
        if (trouve != null) {
            System.out.println("  ✓ Passager trouvé: " + trouve.getNomComplet());
        }

        // Test 3: Chercher par passeport
        System.out.println("\n→ Test 3: Recherche par numéro de passeport");
        Passager parPasseport = passagerDAO.chercherParPasseport("MA789012");
        if (parPasseport != null) {
            System.out.println("  ✓ Passager trouvé: " + parPasseport.getNomComplet());
        }

        // Test 4: Modifier un passager
        System.out.println("\n→ Test 4: Modification d'un passager");
        p1.setTelephone("+212611111111");
        p1.setEmail("nouveau.email@test.com");
        if (passagerDAO.modifier(p1)) {
            System.out.println("  ✓ Passager modifié avec succès");
        }

        // Test 5: Lister tous les passagers
        System.out.println("\n→ Test 5: Liste de tous les passagers");
        List<Passager> passagers = passagerDAO.listerTous();
        System.out.println("  Nombre de passagers: " + passagers.size());
        for (Passager p : passagers) {
            System.out.println("  - " + p.getNomComplet() + " (" + p.getNumPasseport() + ")");
        }

        // Test 6: Rechercher des passagers
        System.out.println("\n→ Test 6: Recherche par critère");
        List<Passager> resultats = passagerDAO.rechercher("ALI");
        System.out.println("  Résultats trouvés: " + resultats.size());
        for (Passager p : resultats) {
            System.out.println("  - " + p.getNomComplet());
        }

        System.out.println("\n✓ Tests des passagers terminés");
    }

    private static void testBillets() throws SQLException {
        System.out.println("\n3. TEST DES OPÉRATIONS SUR LES BILLETS");
        System.out.println("─────────────────────────────────────────────────────");

        BilletDAO billetDAO = new BilletDAO();
        PassagerDAO passagerDAO = new PassagerDAO();

        // Récupérer un passager existant
        List<Passager> passagers = passagerDAO.listerTous();
        if (passagers.isEmpty()) {
            System.out.println("✗ Aucun passager trouvé pour les tests");
            return;
        }

        Passager passager = passagers.get(0);

        // Test 1: Ajouter des billets
        System.out.println("\n→ Test 1: Ajout de billets");

        Billet b1 = new Billet(
                passager.getIdPassager(),
                ClasseBillet.ECONOMIQUE,
                1500.00,
                StatutBillet.RESERVE,
                LocalDate.now(),
                "AT123",
                "12A");

        Billet b2 = new Billet(
                passager.getIdPassager(),
                ClasseBillet.BUSINESS,
                5000.00,
                StatutBillet.RESERVE,
                LocalDate.now(),
                "MC456",
                "5F");

        if (billetDAO.ajouter(b1)) {
            System.out.println("  ✓ Billet 1 ajouté: N° " + b1.getNumBillet() + " (Vol: " + b1.getNumVol() + ")");
        }

        if (billetDAO.ajouter(b2)) {
            System.out.println("  ✓ Billet 2 ajouté: N° " + b2.getNumBillet() + " (Vol: " + b2.getNumVol() + ")");
        }

        // Test 2: Chercher un billet
        System.out.println("\n→ Test 2: Recherche de billet par numéro");
        Billet trouve = billetDAO.chercher(b1.getNumBillet());
        if (trouve != null) {
            System.out.println("  ✓ Billet trouvé: N° " + trouve.getNumBillet() +
                    " - Tarif: " + trouve.getTarif() + " DH");
        }

        // Test 3: Vérifier disponibilité siège
        System.out.println("\n→ Test 3: Vérification disponibilité siège");
        boolean dispo = billetDAO.siegeDisponible("AT123", "12A");
        System.out.println("  Siège 12A du vol AT123 disponible: " + (dispo ? "Non" : "Oui (déjà réservé)"));

        boolean dispo2 = billetDAO.siegeDisponible("AT123", "15C");
        System.out.println("  Siège 15C du vol AT123 disponible: " + (dispo2 ? "Oui" : "Non"));

        // Test 4: Modifier un billet
        System.out.println("\n→ Test 4: Modification d'un billet");
        b1.setStatut(StatutBillet.MODIFIE);
        b1.setNumSiege("12B");
        if (billetDAO.modifier(b1)) {
            System.out.println("  ✓ Billet modifié avec succès");
        }

        // Test 5: Lister tous les billets
        System.out.println("\n→ Test 5: Liste de tous les billets");
        List<Billet> billets = billetDAO.listerTous();
        System.out.println("  Nombre de billets: " + billets.size());
        for (Billet b : billets) {
            System.out.println("  - Billet N° " + b.getNumBillet() +
                    " | Vol: " + b.getNumVol() +
                    " | Classe: " + b.getClasse().getLibelle() +
                    " | Statut: " + b.getStatut().getLibelle());
        }

        // Test 6: Lister billets d'un passager
        System.out.println("\n→ Test 6: Billets d'un passager spécifique");
        List<Billet> billetsPassager = billetDAO.listerParPassager(passager.getIdPassager());
        System.out.println("  Billets de " + passager.getNomComplet() + ": " + billetsPassager.size());
        for (Billet b : billetsPassager) {
            System.out.println("  - Vol: " + b.getNumVol() + " | Tarif: " + b.getTarif() + " DH");
        }

        // Test 7: Rechercher par vol
        System.out.println("\n→ Test 7: Recherche par numéro de vol");
        List<Billet> billetsVol = billetDAO.rechercherParVol("AT123");
        System.out.println("  Billets trouvés pour le vol AT123: " + billetsVol.size());

        // Test 8: Test de calcul de prix
        System.out.println("\n→ Test 8: Calcul de prix avec réductions");
        double prixAdulte = b1.calculerPrixFinal(TypePassager.ADULTE);
        double prixEnfant = b1.calculerPrixFinal(TypePassager.ENFANT);
        double prixBebe = b1.calculerPrixFinal(TypePassager.BEBE);
        double prixSenior = b1.calculerPrixFinal(TypePassager.SENIOR);

        System.out.println("  Tarif de base: " + b1.getTarif() + " DH");
        System.out.println("  - Adulte: " + prixAdulte + " DH (100%)");
        System.out.println("  - Enfant: " + prixEnfant + " DH (70%)");
        System.out.println("  - Bébé: " + prixBebe + " DH (10%)");
        System.out.println("  - Senior: " + prixSenior + " DH (85%)");

        System.out.println("\n✓ Tests des billets terminés");
    }
}