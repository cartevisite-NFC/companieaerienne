package src.models;

public enum TypePassager {
    ADULTE("Adulte"),
    ENFANT("Enfant"),
    BEBE("Bébé"),
    SENIOR("Senior");

    private final String libelle;

    TypePassager(String libelle) {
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