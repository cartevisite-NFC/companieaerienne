package src.gui;

import src.dao.UtilisateurDAO;
import src.models.Utilisateur;
import src.models.Role; // ✔ remplacé RoleUtilisateur par Role

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;

public class InscriptionDialog extends JDialog {
    private UtilisateurDAO utilisateurDAO;
    private JTextField txtUsername, txtNom, txtPrenom, txtEmail, txtTelephone;
    private JPasswordField txtPassword, txtPasswordConfirm;
    private boolean inscriptionReussie = false;
    private String nomUtilisateur;

    public InscriptionDialog(Frame parent, UtilisateurDAO dao) {
        super(parent, "Inscription - Nouveau Client", true);
        this.utilisateurDAO = dao;
        initComponents();
    }

    private void initComponents() {
        setSize(450, 550);
        setLocationRelativeTo(getParent());
        setResizable(false);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Titre
        JLabel titleLabel = new JLabel("Créer un Compte Client", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 20));
        titleLabel.setForeground(new Color(52, 152, 219));
        mainPanel.add(titleLabel, BorderLayout.NORTH);

        // Formulaire
        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(8, 10, 8, 10);

        int row = 0;

        addFormField(formPanel, gbc, row++, "Nom d'utilisateur *:", txtUsername = new JTextField(20));
        txtUsername.setToolTipText("Min. 3 caractères");

        addFormField(formPanel, gbc, row++, "Mot de passe *:", txtPassword = new JPasswordField(20));
        txtPassword.setToolTipText("Min. 6 caractères");

        addFormField(formPanel, gbc, row++, "Confirmer mot de passe *:", txtPasswordConfirm = new JPasswordField(20));

        addFormField(formPanel, gbc, row++, "Nom *:", txtNom = new JTextField(20));

        addFormField(formPanel, gbc, row++, "Prénom *:", txtPrenom = new JTextField(20));

        addFormField(formPanel, gbc, row++, "Email *:", txtEmail = new JTextField(20));

        addFormField(formPanel, gbc, row++, "Téléphone:", txtTelephone = new JTextField(20));

        mainPanel.add(formPanel, BorderLayout.CENTER);

        // Boutons
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));

        JButton btnInscrire = new JButton("S'inscrire");
        btnInscrire.setFont(new Font("Arial", Font.BOLD, 14));
        btnInscrire.setBackground(new Color(46, 204, 113));
        btnInscrire.setForeground(Color.WHITE);
        btnInscrire.setFocusPainted(false);
        btnInscrire.addActionListener(e -> inscrire());

        JButton btnAnnuler = new JButton("Annuler");
        btnAnnuler.setFont(new Font("Arial", Font.PLAIN, 14));
        btnAnnuler.addActionListener(e -> dispose());

        btnPanel.add(btnInscrire);
        btnPanel.add(btnAnnuler);

        mainPanel.add(btnPanel, BorderLayout.SOUTH);

        add(mainPanel);
    }

    private void addFormField(JPanel panel, GridBagConstraints gbc, int row, String label, JTextField field) {
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0.3;
        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("Arial", Font.PLAIN, 13));
        panel.add(lbl, gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.7;
        field.setFont(new Font("Arial", Font.PLAIN, 13));
        panel.add(field, gbc);
    }

    private void inscrire() {
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword());
        String passwordConfirm = new String(txtPasswordConfirm.getPassword());
        String nom = txtNom.getText().trim();
        String prenom = txtPrenom.getText().trim();
        String email = txtEmail.getText().trim();
        String telephone = txtTelephone.getText().trim();

        if (username.isEmpty() || password.isEmpty() || nom.isEmpty() ||
                prenom.isEmpty() || email.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Veuillez remplir tous les champs obligatoires (*)",
                    "Champs manquants",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (username.length() < 3) {
            JOptionPane.showMessageDialog(this,
                    "Le nom d'utilisateur doit contenir au moins 3 caractères",
                    "Nom d'utilisateur invalide",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (password.length() < 6) {
            JOptionPane.showMessageDialog(this,
                    "Le mot de passe doit contenir au moins 6 caractères",
                    "Mot de passe trop court",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (!password.equals(passwordConfirm)) {
            JOptionPane.showMessageDialog(this,
                    "Les mots de passe ne correspondent pas",
                    "Erreur de confirmation",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (!email.contains("@") || !email.contains(".")) {
            JOptionPane.showMessageDialog(this,
                    "Veuillez entrer une adresse email valide",
                    "Email invalide",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        // ✔ Remplacement RoleUtilisateur par Role
        Utilisateur user = new Utilisateur(username, password, nom, prenom, email, telephone, Role.CLIENT);

        try {
            if (utilisateurDAO.inscrire(user)) {
                inscriptionReussie = true;
                nomUtilisateur = username;

                JOptionPane.showMessageDialog(this,
                        "Inscription réussie!\n\n" +
                                "Nom d'utilisateur: " + username + "\n" +
                                "Vous pouvez maintenant vous connecter.",
                        "Succès",
                        JOptionPane.INFORMATION_MESSAGE);

                dispose();
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                    "Erreur lors de l'inscription:\n" + e.getMessage(),
                    "Erreur",
                    JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }

    public boolean isInscriptionReussie() {
        return inscriptionReussie;
    }

    public String getNomUtilisateur() {
        return nomUtilisateur;
    }
}
