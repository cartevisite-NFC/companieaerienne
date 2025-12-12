package src.models;

public enum StatutBillet {
    RESERVE("Réservé"),
    ANNULE("Annulé"),
    REMBOURSE("Remboursé"),
    MODIFIE("Modifié");

    private final String libelle;

    StatutBillet(String libelle) {
        this.libelle = libelle;
    }

    public String getLibelle() {
        return libelle;
    }

    @Override
    public String toString() {
        return libelle;
    }
}