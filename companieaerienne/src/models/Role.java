package src.models;

public enum Role {
    ADMIN("Administrateur", true, true, true, true),
    CLIENT("Client", false, false, false, false),
    HOTESSE("Hôtesse", false, true, true, false),
    AGENT_SECURITE("Agent Sécurité", false, false, false, true),
    RESPONSABLE_CLIENTELE("Responsable Clientèle", false, false, false, true);

    private final String description;
    private final boolean canManageUsers;
    private final boolean canManagePassagers;
    private final boolean canManageBillets;
    private final boolean canAccessDashboard;

    // Constructeur de l’enum
    Role(String description, boolean canManageUsers, boolean canManagePassagers,
            boolean canManageBillets, boolean canAccessDashboard) {
        this.description = description;
        this.canManageUsers = canManageUsers;
        this.canManagePassagers = canManagePassagers;
        this.canManageBillets = canManageBillets;
        this.canAccessDashboard = canAccessDashboard;
    }

    // Méthodes d’accès aux permissions
    public boolean canManageUsers() {
        return canManageUsers;
    }

    public boolean canManagePassagers() {
        return canManagePassagers;
    }

    public boolean canManageBillets() {
        return canManageBillets;
    }

    public boolean canAccessSecurityDashboard() {
        return this == AGENT_SECURITE;
    }

    public boolean canAccessClienteleDashboard() {
        return this == RESPONSABLE_CLIENTELE;
    }

    public String getDescription() {
        return description;
    }

    public String getLibelle() {
        return description;
    }

}
