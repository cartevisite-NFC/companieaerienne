package src.gui;

import src.dao.UtilisateurDAO;
import src.models.Utilisateur;
import src.models.Role;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;

public class LoginFrame extends JFrame {
    private UtilisateurDAO utilisateurDAO;
    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JButton btnLogin, btnInscription;
    private JLabel lblStatus;

    public LoginFrame() {
        utilisateurDAO = new UtilisateurDAO();
        initComponents();
    }

    private void initComponents() {
        setTitle("Connexion - Compagnie Aérienne");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(500, 400);
        setLocationRelativeTo(null);
        setResizable(false);

        // Panel principal avec gradient
        JPanel mainPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
                GradientPaint gp = new GradientPaint(0, 0, new Color(52, 152, 219),
                        0, getHeight(), new Color(41, 128, 185));
                g2d.setPaint(gp);
                g2d.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        mainPanel.setLayout(new GridBagLayout());

        // Panel de connexion
        JPanel loginPanel = new JPanel();
        loginPanel.setBackground(Color.WHITE);
        loginPanel.setLayout(new GridBagLayout());
        loginPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(52, 152, 219), 3),
                BorderFactory.createEmptyBorder(30, 40, 30, 40)));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(10, 10, 10, 10);

        // Logo/Titre
        JLabel lblTitle = new JLabel("✈️ COMPAGNIE AÉRIENNE", SwingConstants.CENTER);
        lblTitle.setFont(new Font("Arial", Font.BOLD, 24));
        lblTitle.setForeground(new Color(52, 152, 219));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        loginPanel.add(lblTitle, gbc);

        JLabel lblSubtitle = new JLabel("Système de Gestion", SwingConstants.CENTER);
        lblSubtitle.setFont(new Font("Arial", Font.PLAIN, 14));
        lblSubtitle.setForeground(Color.GRAY);
        gbc.gridy = 1;
        loginPanel.add(lblSubtitle, gbc);

        // Espace
        gbc.gridy = 2;
        gbc.insets = new Insets(20, 10, 10, 10);
        loginPanel.add(Box.createVerticalStrut(20), gbc);

        // Nom d'utilisateur
        gbc.gridwidth = 1;
        gbc.gridy = 3;
        gbc.gridx = 0;
        gbc.insets = new Insets(5, 10, 5, 10);
        JLabel lblUsername = new JLabel("👤 Nom d'utilisateur:");
        lblUsername.setFont(new Font("Arial", Font.BOLD, 13));
        loginPanel.add(lblUsername, gbc);

        gbc.gridx = 1;
        txtUsername = new JTextField(15);
        txtUsername.setFont(new Font("Arial", Font.PLAIN, 13));
        txtUsername.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200)),
                BorderFactory.createEmptyBorder(5, 10, 5, 10)));
        loginPanel.add(txtUsername, gbc);

        // Mot de passe
        gbc.gridy = 4;
        gbc.gridx = 0;
        JLabel lblPassword = new JLabel("🔒 Mot de passe:");
        lblPassword.setFont(new Font("Arial", Font.BOLD, 13));
        loginPanel.add(lblPassword, gbc);

        gbc.gridx = 1;
        txtPassword = new JPasswordField(15);
        txtPassword.setFont(new Font("Arial", Font.PLAIN, 13));
        txtPassword.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200)),
                BorderFactory.createEmptyBorder(5, 10, 5, 10)));
        txtPassword.addActionListener(e -> seConnecter());
        loginPanel.add(txtPassword, gbc);

        // Message de statut
        gbc.gridy = 5;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        lblStatus = new JLabel(" ", SwingConstants.CENTER);
        lblStatus.setFont(new Font("Arial", Font.PLAIN, 12));
        lblStatus.setForeground(Color.RED);
        loginPanel.add(lblStatus, gbc);

        // Boutons
        gbc.gridy = 6;
        gbc.insets = new Insets(20, 10, 5, 10);
        JPanel btnPanel = new JPanel(new GridLayout(1, 2, 15, 0));
        btnPanel.setOpaque(false);

        btnLogin = new JButton("Se Connecter");
        btnLogin.setFont(new Font("Arial", Font.BOLD, 14));
        btnLogin.setBackground(new Color(46, 204, 113));
        btnLogin.setForeground(Color.WHITE);
        btnLogin.setFocusPainted(false);
        btnLogin.setBorderPainted(false);
        btnLogin.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnLogin.addActionListener(e -> seConnecter());

        btnInscription = new JButton("S'inscrire");
        btnInscription.setFont(new Font("Arial", Font.BOLD, 14));
        btnInscription.setBackground(new Color(52, 152, 219));
        btnInscription.setForeground(Color.WHITE);
        btnInscription.setFocusPainted(false);
        btnInscription.setBorderPainted(false);
        btnInscription.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnInscription.addActionListener(e -> afficherInscription());

        btnPanel.add(btnLogin);
        btnPanel.add(btnInscription);
        loginPanel.add(btnPanel, gbc);

        // Lien aide
        gbc.gridy = 7;
        gbc.insets = new Insets(10, 10, 5, 10);
        JLabel lblHelp = new JLabel("<html><u>Comptes de test disponibles</u></html>", SwingConstants.CENTER);
        lblHelp.setFont(new Font("Arial", Font.PLAIN, 11));
        lblHelp.setForeground(new Color(52, 152, 219));
        lblHelp.setCursor(new Cursor(Cursor.HAND_CURSOR));
        lblHelp.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                afficherComptesTest();
            }
        });
        loginPanel.add(lblHelp, gbc);

        // Ajouter le panel de connexion au panel principal
        mainPanel.add(loginPanel);

        add(mainPanel);

        // Appliquer le look and feel
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            SwingUtilities.updateComponentTreeUI(this);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void seConnecter() {
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            afficherErreur("Veuillez remplir tous les champs");
            return;
        }

        try {
            Utilisateur user = utilisateurDAO.authentifier(username, password);

            if (user != null) {
                lblStatus.setForeground(new Color(46, 204, 113));
                lblStatus.setText("✓ Connexion réussie!");

                // Ouvrir la fenêtre principale
                SwingUtilities.invokeLater(() -> {
                    MainFrame mainFrame = new MainFrame(user);
                    mainFrame.setVisible(true);
                    LoginFrame.this.dispose();
                });
            } else {
                afficherErreur("Nom d'utilisateur ou mot de passe incorrect");
            }
        } catch (SQLException e) {
            if (e.getMessage().contains("suspendu") || e.getMessage().contains("inactif")) {
                afficherErreur("Votre compte est " + e.getMessage());
            } else {
                afficherErreur("Erreur de connexion: " + e.getMessage());
            }
            e.printStackTrace();
        }
    }

    private void afficherInscription() {
        InscriptionDialog dialog = new InscriptionDialog(this, utilisateurDAO);
        dialog.setVisible(true);

        if (dialog.isInscriptionReussie()) {
            txtUsername.setText(dialog.getNomUtilisateur());
            lblStatus.setForeground(new Color(46, 204, 113));
            lblStatus.setText("✓ Inscription réussie! Vous pouvez vous connecter.");
        }
    }

    private void afficherComptesTest() {
        String message = "COMPTES DE TEST DISPONIBLES:\n\n" +
                "👤 CLIENT:\n" +
                "   Nom: m.alami | Mot de passe: pass123\n\n" +
                "👩 HÔTESSE:\n" +
                "   Nom: hotesse1 | Mot de passe: hotesse123\n\n" +
                "📊 RESPONSABLE CLIENTÈLE:\n" +
                "   Nom: resp.client | Mot de passe: resp123\n\n" +
                "🛡️ SÉCURITÉ:\n" +
                "   Nom: securite1 | Mot de passe: secu123\n\n" +
                "⚙️ ADMIN:\n" +
                "   Nom: admin | Mot de passe: admin123";

        JTextArea textArea = new JTextArea(message);
        textArea.setEditable(false);
        textArea.setFont(new Font("Monospaced", Font.PLAIN, 12));

        JOptionPane.showMessageDialog(this,
                new JScrollPane(textArea),
                "Comptes de Test",
                JOptionPane.INFORMATION_MESSAGE);
    }

    private void afficherErreur(String message) {
        lblStatus.setForeground(Color.RED);
        lblStatus.setText("✗ " + message);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            LoginFrame frame = new LoginFrame();
            frame.setVisible(true);
        });
    }
}