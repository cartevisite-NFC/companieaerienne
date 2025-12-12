package src.gui;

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

public class PassagerPanel extends JPanel {
    private PassagerDAO passagerDAO;
    private JTable table;
    private DefaultTableModel tableModel;

    // Champs de formulaire
    private JTextField txtId, txtNom, txtPrenom, txtPasseport, txtEmail, txtTelephone, txtRecherche;
    private JComboBox<String> cmbNationalite, cmbTypePassager, cmbGenre;
    private JTextField txtDateNaissance;

    // Boutons
    private JButton btnAjouter, btnModifier, btnSupprimer, btnNouveau, btnRechercher, btnActualiser;

    public PassagerPanel() {
        passagerDAO = new PassagerDAO();
        initComponents();
        chargerPassagers();
    }

    private void initComponents() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // Panneau supérieur avec titre et recherche
        add(createHeaderPanel(), BorderLayout.NORTH);

        // Panneau central avec table
        add(createTablePanel(), BorderLayout.CENTER);

        // Panneau de droite avec formulaire
        add(createFormPanel(), BorderLayout.EAST);
    }

    private JPanel createHeaderPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));

        // Titre
        JLabel titleLabel = new JLabel("Gestion des Passagers");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 20));
        titleLabel.setForeground(new Color(0, 51, 102));
        panel.add(titleLabel, BorderLayout.WEST);

        // Barre de recherche
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        txtRecherche = new JTextField(20);
        txtRecherche.setToolTipText("Rechercher par nom ou prénom");

        btnRechercher = new JButton("🔍 Rechercher");
        btnRechercher.addActionListener(e -> rechercherPassagers());

        btnActualiser = new JButton("🔄 Actualiser");
        btnActualiser.addActionListener(e -> chargerPassagers());

        searchPanel.add(new JLabel("Recherche:"));
        searchPanel.add(txtRecherche);
        searchPanel.add(btnRechercher);
        searchPanel.add(btnActualiser);

        panel.add(searchPanel, BorderLayout.EAST);

        return panel;
    }

    private JScrollPane createTablePanel() {
        // Colonnes du tableau
        String[] columns = { "ID", "Nom", "Prénom", "Date Naissance", "Passeport",
                "Nationalité", "Type", "Genre", "Email", "Téléphone" };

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

        // Ajuster la largeur des colonnes
        table.getColumnModel().getColumn(0).setPreferredWidth(50);
        table.getColumnModel().getColumn(1).setPreferredWidth(100);
        table.getColumnModel().getColumn(2).setPreferredWidth(100);
        table.getColumnModel().getColumn(3).setPreferredWidth(100);
        table.getColumnModel().getColumn(4).setPreferredWidth(100);

        // Listener pour sélection
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                chargerPassagerSelectionne();
            }
        });

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Liste des Passagers"));

        return scrollPane;
    }

    private JPanel createFormPanel() {
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setPreferredSize(new Dimension(400, 0));
        mainPanel.setBorder(BorderFactory.createTitledBorder("Détails du Passager"));

        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 5, 5, 5);

        int row = 0;

        // ID (lecture seule)
        addFormField(formPanel, gbc, row++, "ID:", txtId = createTextField(false));
        txtId.setBackground(Color.LIGHT_GRAY);

        // Nom
        addFormField(formPanel, gbc, row++, "Nom *:", txtNom = createTextField(true));

        // Prénom
        addFormField(formPanel, gbc, row++, "Prénom *:", txtPrenom = createTextField(true));

        // Date de naissance
        addFormField(formPanel, gbc, row++, "Date Naissance * (YYYY-MM-DD):",
                txtDateNaissance = createTextField(true));
        txtDateNaissance.setToolTipText("Format: YYYY-MM-DD (ex: 1990-05-15)");

        // Numéro de passeport
        addFormField(formPanel, gbc, row++, "N° Passeport *:", txtPasseport = createTextField(true));

        // Nationalité
        gbc.gridx = 0;
        gbc.gridy = row;
        formPanel.add(new JLabel("Nationalité:"), gbc);
        gbc.gridx = 1;
        cmbNationalite = new JComboBox<>();
        for (Nationalite nat : Nationalite.values()) {
            cmbNationalite.addItem(nat.getLibelle());
        }
        formPanel.add(cmbNationalite, gbc);
        row++;

        // Type passager
        gbc.gridx = 0;
        gbc.gridy = row;
        formPanel.add(new JLabel("Type Passager:"), gbc);
        gbc.gridx = 1;
        cmbTypePassager = new JComboBox<>();
        for (TypePassager type : TypePassager.values()) {
            cmbTypePassager.addItem(type.getLibelle());
        }
        formPanel.add(cmbTypePassager, gbc);
        row++;

        // Genre
        gbc.gridx = 0;
        gbc.gridy = row;
        formPanel.add(new JLabel("Genre:"), gbc);
        gbc.gridx = 1;
        cmbGenre = new JComboBox<>();
        for (Genre genre : Genre.values()) {
            cmbGenre.addItem(genre.getLibelle());
        }
        formPanel.add(cmbGenre, gbc);
        row++;

        // Email
        addFormField(formPanel, gbc, row++, "Email:", txtEmail = createTextField(true));

        // Téléphone
        addFormField(formPanel, gbc, row++, "Téléphone:", txtTelephone = createTextField(true));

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

        btnNouveau.addActionListener(e -> nouveauPassager());
        btnAjouter.addActionListener(e -> ajouterPassager());
        btnModifier.addActionListener(e -> modifierPassager());
        btnSupprimer.addActionListener(e -> supprimerPassager());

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

    // Suite de PassagerPanel.java - Méthodes d'action

    private void chargerPassagers() {
        try {
            List<Passager> passagers = passagerDAO.listerTous();
            afficherPassagers(passagers);
        } catch (SQLException e) {
            showError("Erreur lors du chargement des passagers", e);
        }
    }

    private void afficherPassagers(List<Passager> passagers) {
        tableModel.setRowCount(0);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");

        for (Passager p : passagers) {
            Object[] row = {
                    p.getIdPassager(),
                    p.getNom(),
                    p.getPrenom(),
                    p.getDateNaissance().format(formatter),
                    p.getNumPasseport(),
                    p.getNationalite().getLibelle(),
                    p.getTypePassager().getLibelle(),
                    p.getGenre().getLibelle(),
                    p.getEmail(),
                    p.getTelephone()
            };
            tableModel.addRow(row);
        }
    }

    private void chargerPassagerSelectionne() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow >= 0) {
            Integer id = (Integer) tableModel.getValueAt(selectedRow, 0);
            try {
                Passager passager = passagerDAO.chercher(id);
                if (passager != null) {
                    afficherPassager(passager);
                }
            } catch (SQLException e) {
                showError("Erreur lors du chargement du passager", e);
            }
        }
    }

    private void afficherPassager(Passager p) {
        txtId.setText(p.getIdPassager().toString());
        txtNom.setText(p.getNom());
        txtPrenom.setText(p.getPrenom());
        txtDateNaissance.setText(p.getDateNaissance().toString());
        txtPasseport.setText(p.getNumPasseport());
        cmbNationalite.setSelectedItem(p.getNationalite().getLibelle());
        cmbTypePassager.setSelectedItem(p.getTypePassager().getLibelle());
        cmbGenre.setSelectedItem(p.getGenre().getLibelle());
        txtEmail.setText(p.getEmail());
        txtTelephone.setText(p.getTelephone());
    }

    private void nouveauPassager() {
        viderFormulaire();
        txtNom.requestFocus();
    }

    private void viderFormulaire() {
        txtId.setText("");
        txtNom.setText("");
        txtPrenom.setText("");
        txtDateNaissance.setText("");
        txtPasseport.setText("");
        txtEmail.setText("");
        txtTelephone.setText("");
        cmbNationalite.setSelectedIndex(0);
        cmbTypePassager.setSelectedIndex(0);
        cmbGenre.setSelectedIndex(0);
    }

    private void ajouterPassager() {
        try {
            Passager passager = creerPassagerDepuisFormulaire();

            if (passagerDAO.ajouter(passager)) {
                JOptionPane.showMessageDialog(this,
                        "Passager ajouté avec succès!",
                        "Succès",
                        JOptionPane.INFORMATION_MESSAGE);
                chargerPassagers();
                viderFormulaire();
            }
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this,
                    e.getMessage(),
                    "Données invalides",
                    JOptionPane.WARNING_MESSAGE);
        } catch (SQLException e) {
            if (e.getMessage().contains("duplicate key")) {
                JOptionPane.showMessageDialog(this,
                        "Ce numéro de passeport existe déjà!",
                        "Erreur",
                        JOptionPane.ERROR_MESSAGE);
            } else {
                showError("Erreur lors de l'ajout du passager", e);
            }
        }
    }

    private void modifierPassager() {
        if (txtId.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Veuillez sélectionner un passager à modifier",
                    "Attention",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            Passager passager = creerPassagerDepuisFormulaire();
            passager.setIdPassager(Integer.parseInt(txtId.getText()));

            int confirm = JOptionPane.showConfirmDialog(this,
                    "Voulez-vous vraiment modifier ce passager?",
                    "Confirmation",
                    JOptionPane.YES_NO_OPTION);

            if (confirm == JOptionPane.YES_OPTION) {
                if (passagerDAO.modifier(passager)) {
                    JOptionPane.showMessageDialog(this,
                            "Passager modifié avec succès!",
                            "Succès",
                            JOptionPane.INFORMATION_MESSAGE);
                    chargerPassagers();
                }
            }
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this,
                    e.getMessage(),
                    "Données invalides",
                    JOptionPane.WARNING_MESSAGE);
        } catch (SQLException e) {
            showError("Erreur lors de la modification du passager", e);
        }
    }

    private void supprimerPassager() {
        if (txtId.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Veuillez sélectionner un passager à supprimer",
                    "Attention",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "Voulez-vous vraiment supprimer ce passager?\n" +
                        "Cette action supprimera également tous ses billets!",
                "Confirmation",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            try {
                Integer id = Integer.parseInt(txtId.getText());
                if (passagerDAO.supprimer(id)) {
                    JOptionPane.showMessageDialog(this,
                            "Passager supprimé avec succès!",
                            "Succès",
                            JOptionPane.INFORMATION_MESSAGE);
                    chargerPassagers();
                    viderFormulaire();
                }
            } catch (SQLException e) {
                showError("Erreur lors de la suppression du passager", e);
            }
        }
    }

    private void rechercherPassagers() {
        String critere = txtRecherche.getText().trim();

        if (critere.isEmpty()) {
            chargerPassagers();
            return;
        }

        try {
            List<Passager> passagers = passagerDAO.rechercher(critere);
            afficherPassagers(passagers);

            if (passagers.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "Aucun passager trouvé",
                        "Recherche",
                        JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (SQLException e) {
            showError("Erreur lors de la recherche", e);
        }
    }

    private Passager creerPassagerDepuisFormulaire() {
        // Validation des champs obligatoires
        if (txtNom.getText().trim().isEmpty() ||
                txtPrenom.getText().trim().isEmpty() ||
                txtDateNaissance.getText().trim().isEmpty() ||
                txtPasseport.getText().trim().isEmpty()) {
            throw new IllegalArgumentException("Les champs marqués * sont obligatoires");
        }

        // Parse date
        LocalDate dateNaissance;
        try {
            dateNaissance = LocalDate.parse(txtDateNaissance.getText().trim());
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Format de date invalide. Utilisez: YYYY-MM-DD");
        }

        // Validation de l'âge
        if (dateNaissance.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("La date de naissance ne peut pas être dans le futur");
        }

        // Récupérer les énumérations
        Nationalite nationalite = Nationalite.values()[cmbNationalite.getSelectedIndex()];
        TypePassager typePassager = TypePassager.values()[cmbTypePassager.getSelectedIndex()];
        Genre genre = Genre.values()[cmbGenre.getSelectedIndex()];

        // Créer et retourner le passager
        return new Passager(
                txtNom.getText().trim(),
                txtPrenom.getText().trim(),
                dateNaissance,
                txtPasseport.getText().trim(),
                nationalite,
                typePassager,
                genre,
                txtEmail.getText().trim(),
                txtTelephone.getText().trim());
    }

    private void showError(String message, Exception e) {
        JOptionPane.showMessageDialog(this,
                message + "\n" + e.getMessage(),
                "Erreur",
                JOptionPane.ERROR_MESSAGE);
        e.printStackTrace();
    }
}