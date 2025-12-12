package src.models;

public enum ClasseBillet {
    ECONOMIQUE("Économique"),
    BUSINESS("Business"),
    PREMIERE("Première");

    private final String libelle;

    ClasseBillet(String libelle) {
        this.libelle = libelle;
    }

    public String getLibelle() {
        return libelle;
    }
}
