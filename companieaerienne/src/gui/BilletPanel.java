package src.gui;

import src.dao.BilletDAO;
import src.dao.PassagerDAO;
import src.models.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;

public class BilletPanel extends JPanel {
    private BilletDAO billetDAO;
    private PassagerDAO passagerDAO;
    private JTable table;
    private DefaultTableModel tableModel;

    // Champs de formulaire
    private JTextField txtNumBillet, txtIdPassager, txtTarif, txtDateEmission, txtNumVol, txtNumSiege, txtRecherche;
    private JComboBox<String> cmbClasse, cmbStatut;
    private JButton btnAjouter, btnModifier, btnSupprimer, btnNouveau, btnRechercher, btnActualiser;

    public BilletPanel() {
        billetDAO = new BilletDAO();
        passagerDAO = new PassagerDAO();
        initComponents();
        chargerBillets();
    }

    private void initComponents() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        add(createHeaderPanel(), BorderLayout.NORTH);
        add(createTablePanel(), BorderLayout.CENTER);
        add(createFormPanel(), BorderLayout.EAST);
    }

    private JPanel createHeaderPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));

        JLabel titleLabel = new JLabel("Gestion des Billets");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 20));
        titleLabel.setForeground(new Color(0, 51, 102));
        panel.add(titleLabel, BorderLayout.WEST);

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        txtRecherche = new JTextField(20);
        txtRecherche.setToolTipText("Rechercher par numéro de vol");

        btnRechercher = new JButton("🔍 Rechercher Vol");
        btnRechercher.addActionListener(e -> rechercherBillets());

        btnActualiser = new JButton("🔄 Actualiser");
        btnActualiser.addActionListener(e -> chargerBillets());

        searchPanel.add(new JLabel("N° Vol:"));
        searchPanel.add(txtRecherche);
        searchPanel.add(btnRechercher);
        searchPanel.add(btnActualiser);

        panel.add(searchPanel, BorderLayout.EAST);

        return panel;
    }

    private JScrollPane createTablePanel() {
        String[] columns = { "N° Billet", "ID Passager", "Classe", "Tarif",
                "Statut", "Date Émission", "N° Vol", "Siège" };

        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(tableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setRowHeight(25);
        table.getTableHeader().setReorderingAllowed(false);

        table.getColumnModel().getColumn(0).setPreferredWidth(80);
        table.getColumnModel().getColumn(1).setPreferredWidth(80);
        table.getColumnModel().getColumn(2).setPreferredWidth(100);
        table.getColumnModel().getColumn(3).setPreferredWidth(80);
        table.getColumnModel().getColumn(4).setPreferredWidth(100);

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                chargerBilletSelectionne();
            }
        });

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Liste des Billets"));

        return scrollPane;
    }

    private JPanel createFormPanel() {
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setPreferredSize(new Dimension(400, 0));
        mainPanel.setBorder(BorderFactory.createTitledBorder("Détails du Billet"));

        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 5, 5, 5);

        int row = 0;

        // N° Billet (lecture seule)
        addFormField(formPanel, gbc, row++, "N° Billet:", txtNumBillet = createTextField(false));
        txtNumBillet.setBackground(Color.LIGHT_GRAY);

        // ID Passager
        addFormField(formPanel, gbc, row++, "ID Passager *:", txtIdPassager = createTextField(true));
        txtIdPassager.setToolTipText("Entrez l'ID d'un passager existant");

        // Classe
        gbc.gridx = 0;
        gbc.gridy = row;
        formPanel.add(new JLabel("Classe:"), gbc);
        gbc.gridx = 1;
        cmbClasse = new JComboBox<>();
        for (ClasseBillet classe : ClasseBillet.values()) {
            cmbClasse.addItem(classe.getLibelle());
        }
        formPanel.add(cmbClasse, gbc);
        row++;

        // Tarif
        addFormField(formPanel, gbc, row++, "Tarif (MAD) *:", txtTarif = createTextField(true));
        txtTarif.setToolTipText("Montant en dirhams");

        // Statut
        gbc.gridx = 0;
        gbc.gridy = row;
        formPanel.add(new JLabel("Statut:"), gbc);
        gbc.gridx = 1;
        cmbStatut = new JComboBox<>();
        for (StatutBillet statut : StatutBillet.values()) {
            cmbStatut.addItem(statut.getLibelle());
        }
        formPanel.add(cmbStatut, gbc);
        row++;

        // Date d'émission
        addFormField(formPanel, gbc, row++, "Date Émission * (YYYY-MM-DD):",
                txtDateEmission = createTextField(true));
        txtDateEmission.setToolTipText("Format: YYYY-MM-DD (ex: 2025-11-24)");

        // N° Vol
        addFormField(formPanel, gbc, row++, "N° Vol *:", txtNumVol = createTextField(true));
        txtNumVol.setToolTipText("Ex: AT123, MC456");

        // N° Siège
        addFormField(formPanel, gbc, row++, "N° Siège:", txtNumSiege = createTextField(true));
        txtNumSiege.setToolTipText("Ex: 12A, 25F");

        mainPanel.add(formPanel, BorderLayout.CENTER);
        mainPanel.add(createButtonPanel(), BorderLayout.SOUTH);

        return mainPanel;
    }

    private void addFormField(JPanel panel, GridBagConstraints gbc, int row,
            String label, JTextField field) {
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0.3;
        panel.add(new JLabel(label), gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.7;
        panel.add(field, gbc);
    }

    private JTextField createTextField(boolean editable) {
        JTextField field = new JTextField(20);
        field.setEditable(editable);
        return field;
    }

    private JPanel createButtonPanel() {
        JPanel panel = new JPanel(new GridLayout(2, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 10, 10, 10));

        btnNouveau = createButton("Nouveau", new Color(52, 152, 219));
        btnAjouter = createButton("Ajouter", new Color(46, 204, 113));
        btnModifier = createButton("Modifier", new Color(241, 196, 15));
        btnSupprimer = createButton("Supprimer", new Color(231, 76, 60));

        btnNouveau.addActionListener(e -> nouveauBillet());
        btnAjouter.addActionListener(e -> ajouterBillet());
        btnModifier.addActionListener(e -> modifierBillet());
        btnSupprimer.addActionListener(e -> supprimerBillet());

        panel.add(btnNouveau);
        panel.add(btnAjouter);
        panel.add(btnModifier);
        panel.add(btnSupprimer);

        return panel;
    }

    private JButton createButton(String text, Color color) {
        JButton button = new JButton(text);
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setFont(new Font("Arial", Font.BOLD, 12));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return button;
    }

    private void chargerBillets() {
        try {
            List<Billet> billets = billetDAO.listerTous();
            afficherBillets(billets);
        } catch (SQLException e) {
            showError("Erreur lors du chargement des billets", e);
        }
    }

    private void afficherBillets(List<Billet> billets) {
        tableModel.setRowCount(0);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");

        for (Billet b : billets) {
            Object[] row = {
                    b.getNumBillet(),
                    b.getIdPassager(),
                    b.getClasse().getLibelle(),
                    String.format("%.2f DH", b.getTarif()),
                    b.getStatut().getLibelle(),
                    b.getDateEmission().format(formatter),
                    b.getNumVol(),
                    b.getNumSiege()
            };
            tableModel.addRow(row);
        }
    }

    private void chargerBilletSelectionne() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow >= 0) {
            Integer numBillet = (Integer) tableModel.getValueAt(selectedRow, 0);
            try {
                Billet billet = billetDAO.chercher(numBillet);
                if (billet != null) {
                    afficherBillet(billet);
                }
            } catch (SQLException e) {
                showError("Erreur lors du chargement du billet", e);
            }
        }
    }

    private void afficherBillet(Billet b) {
        txtNumBillet.setText(b.getNumBillet().toString());
        txtIdPassager.setText(b.getIdPassager().toString());
        cmbClasse.setSelectedItem(b.getClasse().getLibelle());
        txtTarif.setText(b.getTarif().toString());
        cmbStatut.setSelectedItem(b.getStatut().getLibelle());
        txtDateEmission.setText(b.getDateEmission().toString());
        txtNumVol.setText(b.getNumVol());
        txtNumSiege.setText(b.getNumSiege());
    }

    // Suite dans la partie suivante...
    // Suite de BilletPanel.java - Méthodes d'action

    private void nouveauBillet() {
        viderFormulaire();
        txtIdPassager.requestFocus();
        txtDateEmission.setText(LocalDate.now().toString());
    }

    private void viderFormulaire() {
        txtNumBillet.setText("");
        txtIdPassager.setText("");
        txtTarif.setText("");
        txtDateEmission.setText("");
        txtNumVol.setText("");
        txtNumSiege.setText("");
        cmbClasse.setSelectedIndex(0);
        cmbStatut.setSelectedIndex(0);
    }

    private void ajouterBillet() {
        try {
            Billet billet = creerBilletDepuisFormulaire();

            // Vérifier que le passager existe
            Passager passager = passagerDAO.chercher(billet.getIdPassager());
            if (passager == null) {
                JOptionPane.showMessageDialog(this,
                        "Le passager avec l'ID " + billet.getIdPassager() + " n'existe pas!",
                        "Erreur",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Vérifier la disponibilité du siège
            if (billet.getNumSiege() != null && !billet.getNumSiege().isEmpty()) {
                if (!billetDAO.siegeDisponible(billet.getNumVol(), billet.getNumSiege())) {
                    int confirm = JOptionPane.showConfirmDialog(this,
                            "Ce siège est déjà réservé! Voulez-vous continuer?",
                            "Attention",
                            JOptionPane.YES_NO_OPTION,
                            JOptionPane.WARNING_MESSAGE);
                    if (confirm != JOptionPane.YES_OPTION) {
                        return;
                    }
                }
            }

            if (billetDAO.ajouter(billet)) {
                JOptionPane.showMessageDialog(this,
                        "Billet ajouté avec succès!\n" +
                                "N° Billet: " + billet.getNumBillet() + "\n" +
                                "Passager: " + passager.getNomComplet(),
                        "Succès",
                        JOptionPane.INFORMATION_MESSAGE);
                chargerBillets();
                viderFormulaire();
            }
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this,
                    e.getMessage(),
                    "Données invalides",
                    JOptionPane.WARNING_MESSAGE);
        } catch (SQLException e) {
            showError("Erreur lors de l'ajout du billet", e);
        }
    }

    private void modifierBillet() {
        if (txtNumBillet.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Veuillez sélectionner un billet à modifier",
                    "Attention",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            Billet billet = creerBilletDepuisFormulaire();
            billet.setNumBillet(Integer.parseInt(txtNumBillet.getText()));

            int confirm = JOptionPane.showConfirmDialog(this,
                    "Voulez-vous vraiment modifier ce billet?",
                    "Confirmation",
                    JOptionPane.YES_NO_OPTION);

            if (confirm == JOptionPane.YES_OPTION) {
                if (billetDAO.modifier(billet)) {
                    JOptionPane.showMessageDialog(this,
                            "Billet modifié avec succès!",
                            "Succès",
                            JOptionPane.INFORMATION_MESSAGE);
                    chargerBillets();
                }
            }
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this,
                    e.getMessage(),
                    "Données invalides",
                    JOptionPane.WARNING_MESSAGE);
        } catch (SQLException e) {
            showError("Erreur lors de la modification du billet", e);
        }
    }

    private void supprimerBillet() {
        if (txtNumBillet.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Veuillez sélectionner un billet à supprimer",
                    "Attention",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "Voulez-vous vraiment supprimer ce billet?",
                "Confirmation",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            try {
                Integer numBillet = Integer.parseInt(txtNumBillet.getText());
                if (billetDAO.supprimer(numBillet)) {
                    JOptionPane.showMessageDialog(this,
                            "Billet supprimé avec succès!",
                            "Succès",
                            JOptionPane.INFORMATION_MESSAGE);
                    chargerBillets();
                    viderFormulaire();
                }
            } catch (SQLException e) {
                showError("Erreur lors de la suppression du billet", e);
            }
        }
    }

    private void rechercherBillets() {
        String numVol = txtRecherche.getText().trim();

        if (numVol.isEmpty()) {
            chargerBillets();
            return;
        }

        try {
            List<Billet> billets = billetDAO.rechercherParVol(numVol);
            afficherBillets(billets);

            if (billets.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "Aucun billet trouvé pour le vol: " + numVol,
                        "Recherche",
                        JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this,
                        billets.size() + " billet(s) trouvé(s) pour le vol: " + numVol,
                        "Recherche",
                        JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (SQLException e) {
            showError("Erreur lors de la recherche", e);
        }
    }

    private Billet creerBilletDepuisFormulaire() {
        // Validation des champs obligatoires
        if (txtIdPassager.getText().trim().isEmpty() ||
                txtTarif.getText().trim().isEmpty() ||
                txtDateEmission.getText().trim().isEmpty() ||
                txtNumVol.getText().trim().isEmpty()) {
            throw new IllegalArgumentException("Les champs marqués * sont obligatoires");
        }

        // Parse ID passager
        Integer idPassager;
        try {
            idPassager = Integer.parseInt(txtIdPassager.getText().trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("L'ID du passager doit être un nombre");
        }

        // Parse tarif
        Double tarif;
        try {
            tarif = Double.parseDouble(txtTarif.getText().trim());
            if (tarif < 0) {
                throw new IllegalArgumentException("Le tarif ne peut pas être négatif");
            }
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Le tarif doit être un nombre valide");
        }

        // Parse date
        LocalDate dateEmission;
        try {
            dateEmission = LocalDate.parse(txtDateEmission.getText().trim());
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Format de date invalide. Utilisez: YYYY-MM-DD");
        }

        // Validation du numéro de vol
        String numVol = txtNumVol.getText().trim();
        if (numVol.length() < 3) {
            throw new IllegalArgumentException("Le numéro de vol doit contenir au moins 3 caractères");
        }

        // Récupérer les énumérations
        ClasseBillet classe = ClasseBillet.values()[cmbClasse.getSelectedIndex()];
        StatutBillet statut = StatutBillet.values()[cmbStatut.getSelectedIndex()];

        // Créer et retourner le billet
        return new Billet(
                idPassager,
                classe,
                tarif,
                statut,
                dateEmission,
                numVol,
                txtNumSiege.getText().trim());
    }

    private void showError(String message, Exception e) {
        JOptionPane.showMessageDialog(this,
                message + "\n" + e.getMessage(),
                "Erreur",
                JOptionPane.ERROR_MESSAGE);
        e.printStackTrace();
    }
}