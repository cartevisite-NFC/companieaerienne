package src.gui;

import src.dao.BilletDAO;
import src.dao.PassagerDAO;
import src.models.*;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class TableauDeBordPanel extends JPanel {
    private BilletDAO billetDAO;
    private PassagerDAO passagerDAO;

    private JTable tablePassagersVol;
    private DefaultTableModel modelPassagersVol;

    private JTable tableStatistiques;
    private DefaultTableModel modelStatistiques;

    private JTextField txtNumVolRecherche;

    private JComboBox<String> cmbPeriode;
    private JButton btnGenererRapport, btnActualiser;

    public TableauDeBordPanel() {
        billetDAO = new BilletDAO();
        passagerDAO = new PassagerDAO();
        initComponents();
    }

    private void initComponents() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // Panneau supérieur avec onglets
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Arial", Font.BOLD, 13));

        // Onglet 1: Liste des passagers par vol (Sécurité)
        tabbedPane.addTab("🛡️ Sécurité - Liste Passagers", createSecurityPanel());

        // Onglet 2: Statistiques clientèle
        tabbedPane.addTab("📊 Responsable Clientèle - Statistiques", createStatsPanel());

        // Onglet 3: Rapport détaillé

        add(tabbedPane, BorderLayout.CENTER);
    }

    // ============================================
    // PANNEAU 1: SÉCURITÉ - LISTE DES PASSAGERS
    // ============================================

    private JPanel createSecurityPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Panneau de recherche
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JLabel lblTitle = new JLabel("🛡️ TABLEAU DE BORD SÉCURITÉ");
        lblTitle.setFont(new Font("Arial", Font.BOLD, 18));
        lblTitle.setForeground(new Color(220, 53, 69));

        JLabel lblVol = new JLabel("N° Vol:");
        txtNumVolRecherche = new JTextField(15);
        JButton btnRechercher = new JButton("🔍 Générer Liste");
        btnRechercher.setBackground(new Color(220, 53, 69));
        btnRechercher.setForeground(Color.WHITE);
        btnRechercher.setFocusPainted(false);
        btnRechercher.addActionListener(e -> genererListePassagers());

        JButton btnImprimer = new JButton("🖨️ Imprimer");
        btnImprimer.addActionListener(e -> imprimerListe());

        searchPanel.add(lblTitle);
        searchPanel.add(Box.createHorizontalStrut(30));
        searchPanel.add(lblVol);
        searchPanel.add(txtNumVolRecherche);
        searchPanel.add(btnRechercher);
        searchPanel.add(btnImprimer);

        // Tableau des passagers
        String[] columns = { "N° Billet", "ID Passager", "Nom Complet", "N° Passeport",
                "Nationalité", "Type", "Genre", "Siège", "Statut" };
        modelPassagersVol = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tablePassagersVol = new JTable(modelPassagersVol);
        tablePassagersVol.setRowHeight(25);
        tablePassagersVol.setFont(new Font("Arial", Font.PLAIN, 12));
        tablePassagersVol.getTableHeader().setFont(new Font("Arial", Font.BOLD, 12));

        JScrollPane scrollPane = new JScrollPane(tablePassagersVol);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Liste des Passagers du Vol"));

        // Panneau d'informations
        JPanel infoPanel = new JPanel(new GridLayout(1, 4, 10, 10));
        infoPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));

        JLabel lblTotal = new JLabel("Total Passagers: 0", SwingConstants.CENTER);
        JLabel lblAdultes = new JLabel("Adultes: 0", SwingConstants.CENTER);
        JLabel lblEnfants = new JLabel("Enfants: 0", SwingConstants.CENTER);
        JLabel lblBebes = new JLabel("Bébés: 0", SwingConstants.CENTER);

        lblTotal.setFont(new Font("Arial", Font.BOLD, 14));
        lblAdultes.setFont(new Font("Arial", Font.PLAIN, 13));
        lblEnfants.setFont(new Font("Arial", Font.PLAIN, 13));
        lblBebes.setFont(new Font("Arial", Font.PLAIN, 13));

        lblTotal.setOpaque(true);
        lblTotal.setBackground(new Color(220, 53, 69));
        lblTotal.setForeground(Color.WHITE);

        infoPanel.add(lblTotal);
        infoPanel.add(lblAdultes);
        infoPanel.add(lblEnfants);
        infoPanel.add(lblBebes);

        panel.add(searchPanel, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(infoPanel, BorderLayout.SOUTH);

        return panel;
    }

    private void genererListePassagers() {
        String numVol = txtNumVolRecherche.getText().trim();

        if (numVol.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Veuillez entrer un numéro de vol",
                    "Attention",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            List<Billet> billets = billetDAO.rechercherParVol(numVol);
            modelPassagersVol.setRowCount(0);

            int totalAdultes = 0, totalEnfants = 0, totalBebes = 0;

            for (Billet billet : billets) {
                if (billet.getStatut() != StatutBillet.ANNULE) {
                    Passager passager = passagerDAO.chercher(billet.getIdPassager());

                    if (passager != null) {
                        Object[] row = {
                                billet.getNumBillet(),
                                passager.getIdPassager(),
                                passager.getNomComplet(),
                                passager.getNumPasseport(),
                                passager.getNationalite().getLibelle(),
                                passager.getTypePassager().getLibelle(),
                                passager.getGenre().getLibelle(),
                                billet.getNumSiege(),
                                billet.getStatut().getLibelle()
                        };
                        modelPassagersVol.addRow(row);

                        // Comptage par type
                        switch (passager.getTypePassager()) {
                            case ADULTE:
                            case SENIOR:
                                totalAdultes++;
                                break;
                            case ENFANT:
                                totalEnfants++;
                                break;
                            case BEBE:
                                totalBebes++;
                                break;
                        }
                    }
                }
            }

            // Mise à jour des compteurs
            Component[] components = ((JPanel) ((BorderLayout) ((JPanel) tablePassagersVol.getParent().getParent()
                    .getParent()).getLayout()).getLayoutComponent(BorderLayout.SOUTH)).getComponents();
            ((JLabel) components[0]).setText("Total Passagers: " + (totalAdultes + totalEnfants + totalBebes));
            ((JLabel) components[1]).setText("Adultes: " + totalAdultes);
            ((JLabel) components[2]).setText("Enfants: " + totalEnfants);
            ((JLabel) components[3]).setText("Bébés: " + totalBebes);

            if (billets.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "Aucun passager trouvé pour le vol: " + numVol,
                        "Information",
                        JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this,
                        "Liste générée avec succès!\n" +
                                "Total: " + (totalAdultes + totalEnfants + totalBebes) + " passagers",
                        "Succès",
                        JOptionPane.INFORMATION_MESSAGE);
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                    "Erreur lors de la génération de la liste: " + e.getMessage(),
                    "Erreur",
                    JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }

    private void imprimerListe() {
        try {
            boolean complete = tablePassagersVol.print(
                    JTable.PrintMode.FIT_WIDTH,
                    null,
                    null,
                    true,
                    null,
                    true);

            if (complete) {
                JOptionPane.showMessageDialog(this,
                        "Impression terminée avec succès",
                        "Impression",
                        JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Erreur lors de l'impression: " + e.getMessage(),
                    "Erreur",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    // ============================================
    // PANNEAU 2: STATISTIQUES CLIENTÈLE
    // ============================================

    private JPanel createStatsPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // En-tête
        JPanel headerPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JLabel lblTitle = new JLabel("📊 TABLEAU DE BORD RESPONSABLE CLIENTÈLE");
        lblTitle.setFont(new Font("Arial", Font.BOLD, 18));
        lblTitle.setForeground(new Color(0, 123, 255));

        cmbPeriode = new JComboBox<>(new String[] { "Aujourd'hui", "Cette Semaine", "Ce Mois", "Tout" });
        btnGenererRapport = new JButton("📊 Générer Statistiques");
        btnGenererRapport.setBackground(new Color(0, 123, 255));
        btnGenererRapport.setForeground(Color.WHITE);
        btnGenererRapport.setFocusPainted(false);
        btnGenererRapport.addActionListener(e -> genererStatistiques());

        btnActualiser = new JButton("🔄 Actualiser");
        btnActualiser.addActionListener(e -> genererStatistiques());

        headerPanel.add(lblTitle);
        headerPanel.add(Box.createHorizontalStrut(30));
        headerPanel.add(new JLabel("Période:"));
        headerPanel.add(cmbPeriode);
        headerPanel.add(btnGenererRapport);
        headerPanel.add(btnActualiser);

        // Tableau de statistiques
        String[] columns = { "Indicateur", "Valeur", "Détails" };
        modelStatistiques = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tableStatistiques = new JTable(modelStatistiques);
        tableStatistiques.setRowHeight(30);
        tableStatistiques.setFont(new Font("Arial", Font.PLAIN, 13));
        tableStatistiques.getTableHeader().setFont(new Font("Arial", Font.BOLD, 13));

        tableStatistiques.getColumnModel().getColumn(0).setPreferredWidth(250);
        tableStatistiques.getColumnModel().getColumn(1).setPreferredWidth(150);
        tableStatistiques.getColumnModel().getColumn(2).setPreferredWidth(350);

        JScrollPane scrollPane = new JScrollPane(tableStatistiques);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Indicateurs de Performance"));

        panel.add(headerPanel, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);

        // Charger les statistiques au démarrage
        genererStatistiques();

        return panel;
    }

    private void genererStatistiques() {
        try {
            modelStatistiques.setRowCount(0);

            List<Passager> passagers = passagerDAO.listerTous();
            List<Billet> billets = billetDAO.listerTous();

            // Statistiques passagers
            int totalPassagers = passagers.size();
            long adultes = passagers.stream().filter(p -> p.getTypePassager() == TypePassager.ADULTE).count();
            long enfants = passagers.stream().filter(p -> p.getTypePassager() == TypePassager.ENFANT).count();
            long bebes = passagers.stream().filter(p -> p.getTypePassager() == TypePassager.BEBE).count();
            long seniors = passagers.stream().filter(p -> p.getTypePassager() == TypePassager.SENIOR).count();

            // Statistiques billets
            int totalBillets = billets.size();
            long reserves = billets.stream().filter(b -> b.getStatut() == StatutBillet.RESERVE).count();
            long annules = billets.stream().filter(b -> b.getStatut() == StatutBillet.ANNULE).count();
            long rembourses = billets.stream().filter(b -> b.getStatut() == StatutBillet.REMBOURSE).count();
            long modifies = billets.stream().filter(b -> b.getStatut() == StatutBillet.MODIFIE).count();

            // Statistiques classes
            long premiere = billets.stream().filter(b -> b.getClasse() == ClasseBillet.PREMIERE).count();
            long business = billets.stream().filter(b -> b.getClasse() == ClasseBillet.BUSINESS).count();
            long economique = billets.stream().filter(b -> b.getClasse() == ClasseBillet.ECONOMIQUE).count();

            // Revenus
            double revenusTotal = billets.stream()
                    .filter(b -> b.getStatut() != StatutBillet.ANNULE && b.getStatut() != StatutBillet.REMBOURSE)
                    .mapToDouble(Billet::getTarif)
                    .sum();

            double revenusRembourses = billets.stream()
                    .filter(b -> b.getStatut() == StatutBillet.REMBOURSE)
                    .mapToDouble(Billet::getTarif)
                    .sum();

            double revenusNets = revenusTotal - revenusRembourses;

            // Taux
            double tauxAnnulation = totalBillets > 0 ? (annules * 100.0 / totalBillets) : 0;
            double tauxRemboursement = totalBillets > 0 ? (rembourses * 100.0 / totalBillets) : 0;

            // Ajouter les lignes au tableau
            addStatRow("👥 Total Passagers", String.valueOf(totalPassagers),
                    String.format("Adultes: %d | Enfants: %d | Bébés: %d | Seniors: %d", adultes, enfants, bebes,
                            seniors));

            addStatRow("🎫 Total Billets", String.valueOf(totalBillets),
                    String.format("Réservés: %d | Annulés: %d | Remboursés: %d | Modifiés: %d", reserves, annules,
                            rembourses, modifies));

            addStatRow("✈️ Répartition Classes", "",
                    String.format("Première: %d | Business: %d | Économique: %d", premiere, business, economique));

            addStatRow("💰 Revenus Totaux", String.format("%.2f DH", revenusTotal),
                    "Montant total des billets vendus");

            addStatRow("💸 Revenus Remboursés", String.format("%.2f DH", revenusRembourses),
                    "Montant total des remboursements");

            addStatRow("💵 Revenus Nets", String.format("%.2f DH", revenusNets),
                    "Revenus après déduction des remboursements");

            addStatRow("📉 Taux d'Annulation", String.format("%.2f%%", tauxAnnulation),
                    String.format("%d billets annulés sur %d", annules, totalBillets));

            addStatRow("📊 Taux de Remboursement", String.format("%.2f%%", tauxRemboursement),
                    String.format("%d billets remboursés sur %d", rembourses, totalBillets));

            // Billets par vol (Top 5)
            Map<String, Integer> billetsParVol = new HashMap<>();
            for (Billet b : billets) {
                billetsParVol.put(b.getNumVol(), billetsParVol.getOrDefault(b.getNumVol(), 0) + 1);
            }

            String topVols = billetsParVol.entrySet().stream()
                    .sorted((e1, e2) -> e2.getValue().compareTo(e1.getValue()))
                    .limit(5)
                    .map(e -> e.getKey() + " (" + e.getValue() + ")")
                    .reduce((a, b) -> a + ", " + b)
                    .orElse("Aucun");

            addStatRow("🔝 Top 5 Vols", "", topVols);

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                    "Erreur lors de la génération des statistiques: " + e.getMessage(),
                    "Erreur",
                    JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }

    private void addStatRow(String indicateur, String valeur, String details) {
        modelStatistiques.addRow(new Object[] { indicateur, valeur, details });
    }
}

// ============================================
// PANNEAU 3: RAPPORTS DÉTAILLÉS
// ============================================
