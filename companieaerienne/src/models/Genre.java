package src.models;

public enum Genre {
    MASCULIN("Masculin"),
    FEMININ("Féminin");

    private final String libelle;

    Genre(String libelle) {
        this.libelle = libelle;
    }

    public String getLibelle() {
        return libelle;
    }
}
