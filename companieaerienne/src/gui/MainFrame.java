package src.gui;

import src.database.DatabaseConnection;
import src.models.Utilisateur;
import src.models.Role;
import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame {
    private Utilisateur utilisateurConnecte;
    private JTabbedPane tabbedPane;
    private PassagerPanel passagerPanel;
    private BilletPanel billetPanel;
    private TableauDeBordPanel tableauDeBordPanel;
    private GestionUtilisateursPanel gestionUtilisateursPanel;
    private JLabel lblUserInfo;

    public MainFrame(Utilisateur utilisateur) {
        this.utilisateurConnecte = utilisateur;
        initComponents();
        configureAccess();
    }

    private void initComponents() {
        // Configuration de la fenêtre principale
        setTitle("Gestion Compagnie Aérienne");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 700);
        setLocationRelativeTo(null);

        // Définir l'icône (optionnel)
        try {
            setIconImage(new ImageIcon(getClass().getResource("/icon.png")).getImage());
        } catch (Exception e) {
            // Icône non trouvée, continuer sans
        }

        // Créer la barre de menu
        createMenuBar();

        // Créer le panneau utilisateur
        JPanel userPanel = createUserPanel();
        add(userPanel, BorderLayout.NORTH);

        // Créer le panneau à onglets
        tabbedPane = new JTabbedPane(JTabbedPane.TOP);
        tabbedPane.setFont(new Font("Arial", Font.PLAIN, 14));

        // Créer les panneaux
        passagerPanel = new PassagerPanel();
        billetPanel = new BilletPanel();
        tableauDeBordPanel = new TableauDeBordPanel();

        // Ajouter les onglets
        tabbedPane.addTab("📋 Gestion des Passagers", passagerPanel);
        tabbedPane.addTab("🎫 Gestion des Billets", billetPanel);
        tabbedPane.addTab("📊 Tableaux de Bord", tableauDeBordPanel);

        // Ajouter l'onglet gestion utilisateurs si admin
        if (utilisateurConnecte.getRole().canManageUsers()) {
            gestionUtilisateursPanel = new GestionUtilisateursPanel();
            tabbedPane.addTab("👥 Gestion Utilisateurs", gestionUtilisateursPanel);
        }

        // Créer le panneau d'accueil
        JPanel welcomePanel = createWelcomePanel();
        tabbedPane.insertTab("🏠 Accueil", null, welcomePanel, "Page d'accueil", 0);

        // Ajouter le panneau à onglets à la fenêtre
        add(tabbedPane, BorderLayout.CENTER);

        // Barre d'état
        JPanel statusBar = createStatusBar();
        add(statusBar, BorderLayout.SOUTH);

        // Appliquer le look and feel
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            SwingUtilities.updateComponentTreeUI(this);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void createMenuBar() {
        JMenuBar menuBar = new JMenuBar();

        // Menu Fichier
        JMenu menuFichier = new JMenu("Fichier");
        menuFichier.setMnemonic('F');

        JMenuItem itemQuitter = new JMenuItem("Quitter");
        itemQuitter.setMnemonic('Q');
        itemQuitter.setAccelerator(KeyStroke.getKeyStroke("ctrl Q"));
        itemQuitter.addActionListener(e -> {
            int response = JOptionPane.showConfirmDialog(
                    this,
                    "Voulez-vous vraiment quitter l'application ?",
                    "Confirmation",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.QUESTION_MESSAGE);
            if (response == JOptionPane.YES_OPTION) {
                DatabaseConnection.closeConnection();
                System.exit(0);
            }
        });

        menuFichier.add(itemQuitter);

        // Menu Gestion
        JMenu menuGestion = new JMenu("Gestion");
        menuGestion.setMnemonic('G');

        JMenuItem itemPassagers = new JMenuItem("Passagers");
        itemPassagers.addActionListener(e -> tabbedPane.setSelectedIndex(1));

        JMenuItem itemBillets = new JMenuItem("Billets");
        itemBillets.addActionListener(e -> tabbedPane.setSelectedIndex(2));

        JMenuItem itemTableaux = new JMenuItem("Tableaux de Bord");
        itemTableaux.addActionListener(e -> tabbedPane.setSelectedIndex(3));

        menuGestion.add(itemPassagers);
        menuGestion.add(itemBillets);
        menuGestion.add(itemTableaux);

        // Menu Aide
        JMenu menuAide = new JMenu("Aide");
        menuAide.setMnemonic('A');

        JMenuItem itemAPropos = new JMenuItem("À propos");
        itemAPropos.addActionListener(e -> showAboutDialog());

        menuAide.add(itemAPropos);

        // Ajouter les menus à la barre
        menuBar.add(menuFichier);
        menuBar.add(menuGestion);
        menuBar.add(menuAide);

        setJMenuBar(menuBar);
    }

    private JPanel createUserPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(0, 51, 102));
        panel.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));

        lblUserInfo = new JLabel();
        lblUserInfo.setForeground(Color.WHITE);
        lblUserInfo.setFont(new Font("Arial", Font.BOLD, 12));
        updateUserInfo();

        JButton btnDeconnexion = new JButton("🚪 Déconnexion");
        btnDeconnexion.setBackground(new Color(220, 53, 69));
        btnDeconnexion.setForeground(Color.WHITE);
        btnDeconnexion.setFocusPainted(false);
        btnDeconnexion.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnDeconnexion.addActionListener(e -> deconnexion());

        panel.add(lblUserInfo, BorderLayout.WEST);
        panel.add(btnDeconnexion, BorderLayout.EAST);

        return panel;
    }

    private void updateUserInfo() {
        String roleIcon = getRoleIcon(utilisateurConnecte.getRole());
        lblUserInfo.setText(roleIcon + " Connecté: " + utilisateurConnecte.getNomComplet() +
                " (" + utilisateurConnecte.getRole().getLibelle() + ")");
    }

    private String getRoleIcon(Role role) {
        switch (role) {
            case ADMIN:
                return "👑";
            case HOTESSE:
                return "👩‍💼";
            case AGENT_SECURITE:
                return "🛡️";
            case RESPONSABLE_CLIENTELE:
                return "📊";
            case CLIENT:
                return "👤";
            default:
                return "👤";
        }
    }

    private void configureAccess() {
        Role role = utilisateurConnecte.getRole();

        // Désactiver les onglets selon les permissions
        if (!role.canManagePassagers()) {
            tabbedPane.setEnabledAt(1, false); // Passagers
        }

        if (!role.canManageBillets()) {
            tabbedPane.setEnabledAt(2, false); // Billets
        }

        if (!role.canAccessSecurityDashboard() && !role.canAccessClienteleDashboard()) {
            tabbedPane.setEnabledAt(3, false); // Tableaux de bord
        }

        // Message de bienvenue
        String message = "Bienvenue " + utilisateurConnecte.getPrenom() + "!\n" +
                "Rôle: " + utilisateurConnecte.getRole().getLibelle() + "\n" +
                utilisateurConnecte.getRole().getDescription();

        JOptionPane.showMessageDialog(this, message, "Connexion Réussie",
                JOptionPane.INFORMATION_MESSAGE);
    }

    private void deconnexion() {
        int confirm = JOptionPane.showConfirmDialog(this,
                "Voulez-vous vraiment vous déconnecter?",
                "Déconnexion",
                JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            dispose();
            SwingUtilities.invokeLater(() -> {
                LoginFrame loginFrame = new LoginFrame();
                loginFrame.setVisible(true);
            });
        }
    }

    private JPanel createWelcomePanel() {
        JPanel panel = new JPanel(new BorderLayout(20, 20));
        panel.setBorder(BorderFactory.createEmptyBorder(40, 40, 40, 40));
        panel.setBackground(new Color(240, 248, 255));

        // Titre
        JLabel titleLabel = new JLabel("Bienvenue dans le Système de Gestion", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 32));
        titleLabel.setForeground(new Color(0, 51, 102));

        JLabel subtitleLabel = new JLabel("Compagnie Aérienne", SwingConstants.CENTER);
        subtitleLabel.setFont(new Font("Arial", Font.PLAIN, 24));
        subtitleLabel.setForeground(new Color(0, 102, 204));

        JPanel titlePanel = new JPanel(new GridLayout(2, 1, 10, 10));
        titlePanel.setOpaque(false);
        titlePanel.add(titleLabel);
        titlePanel.add(subtitleLabel);

        // Boutons d'accès rapide
        JPanel buttonsPanel = new JPanel(new GridLayout(1, 3, 30, 0));
        buttonsPanel.setOpaque(false);
        buttonsPanel.setBorder(BorderFactory.createEmptyBorder(50, 80, 50, 80));

        JButton btnPassagers = createStyledButton("📋 Gérer les Passagers", new Color(52, 152, 219));
        btnPassagers.addActionListener(e -> tabbedPane.setSelectedIndex(1));

        JButton btnBillets = createStyledButton("🎫 Gérer les Billets", new Color(46, 204, 113));
        btnBillets.addActionListener(e -> tabbedPane.setSelectedIndex(2));

        JButton btnTableaux = createStyledButton("📊 Tableaux de Bord", new Color(142, 68, 173));
        btnTableaux.addActionListener(e -> tabbedPane.setSelectedIndex(3));

        buttonsPanel.add(btnPassagers);
        buttonsPanel.add(btnBillets);
        buttonsPanel.add(btnTableaux);

        panel.add(titlePanel, BorderLayout.NORTH);
        panel.add(buttonsPanel, BorderLayout.CENTER);

        return panel;
    }

    private JButton createStyledButton(String text, Color color) {
        JButton button = new JButton(text);
        button.setFont(new Font("Arial", Font.BOLD, 16));
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setPreferredSize(new Dimension(250, 80));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        // Effet hover
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(color.darker());
            }

            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(color);
            }
        });

        return button;
    }

    private JPanel createStatusBar() {
        JPanel statusBar = new JPanel(new BorderLayout());
        statusBar.setBorder(BorderFactory.createEtchedBorder());
        statusBar.setPreferredSize(new Dimension(getWidth(), 25));

        JLabel statusLabel = new JLabel(" État: Prêt");
        statusLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        statusBar.add(statusLabel, BorderLayout.WEST);

        JLabel dateLabel = new JLabel(new java.util.Date().toString() + " ");
        dateLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        statusBar.add(dateLabel, BorderLayout.EAST);

        return statusBar;
    }

    private void showAboutDialog() {
        String message = "Système de Gestion Compagnie Aérienne\n\n" +
                "Version: 1.0\n" +
                "Développé pour le cours POO-Java\n" +
                "Novembre 2025\n\n" +
                "© Tous droits réservés";

        JOptionPane.showMessageDialog(
                this,
                message,
                "À propos",
                JOptionPane.INFORMATION_MESSAGE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            // Lancer d'abord l'écran de connexion
            LoginFrame loginFrame = new LoginFrame();
            loginFrame.setVisible(true);
        });
    }
}