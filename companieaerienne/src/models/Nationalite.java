package src.models;

public enum Nationalite {
    MAROCAINE("Marocaine"),
    FRANCAISE("Française"),
    AMERICAINE("Américaine"),
    BRITANNIQUE("Britannique"),
    ALLEMANDE("Allemande"),
    ESPAGNOLE("Espagnole"),
    ITALIENNE("Italienne"),
    CANADIENNE("Canadienne"),
    AUTRE("Autre");

    private final String libelle;

    Nationalite(String libelle) {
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