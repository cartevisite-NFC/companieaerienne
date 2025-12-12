// src/models/StatutUtilisateur.java
package src.models;

public enum StatutUtilisateur {
    ACTIF("Actif"),
    SUSPENDU("Suspendu");

    private final String libelle;

    StatutUtilisateur(String libelle) {
        this.libelle = libelle;
    }

    public String getLibelle() {
        return libelle;
    }

    public boolean peutSeConnecter() {
        return this == ACTIF;
    }
}
