package src.models;

import java.time.LocalDateTime;
import java.util.Objects;

public class Utilisateur {
    private Integer idUtilisateur;
    private String nomUtilisateur;
    private String motDePasse;
    private String nom;
    private String prenom;
    private String email;
    private String telephone;
    private Role role; // ✔ REMPLACE RoleUtilisateur
    private StatutUtilisateur statut;
    private LocalDateTime dateCreation;
    private LocalDateTime derniereConnexion;

    // Constructeur par défaut
    public Utilisateur() {
        this.role = Role.CLIENT; // ✔ adapté
        this.statut = StatutUtilisateur.ACTIF;
        this.dateCreation = LocalDateTime.now();
    }

    // Constructeur création utilisateur
    public Utilisateur(String nomUtilisateur, String motDePasse, String nom, String prenom,
            String email, String telephone, Role role) {
        this();
        this.nomUtilisateur = nomUtilisateur;
        this.motDePasse = motDePasse;
        this.nom = nom;
        this.prenom = prenom;
        this.email = email;
        this.telephone = telephone;
        this.role = role;
    }

    // Constructeur complet utilisé par UtilisateurDAO
    public Utilisateur(Integer idUtilisateur, String nomUtilisateur, String motDePasse,
            String nom, String prenom, String email, String telephone,
            Role role, StatutUtilisateur statut,
            LocalDateTime dateCreation, LocalDateTime derniereConnexion) {

        this.idUtilisateur = idUtilisateur;
        this.nomUtilisateur = nomUtilisateur;
        this.motDePasse = motDePasse;
        this.nom = nom;
        this.prenom = prenom;
        this.email = email;
        this.telephone = telephone;
        this.role = role;
        this.statut = statut;
        this.dateCreation = dateCreation;
        this.derniereConnexion = derniereConnexion;
    }

    // ----- Getters & Setters -----

    public Integer getIdUtilisateur() {
        return idUtilisateur;
    }

    public void setIdUtilisateur(Integer idUtilisateur) {
        this.idUtilisateur = idUtilisateur;
    }

    public String getNomUtilisateur() {
        return nomUtilisateur;
    }

    public void setNomUtilisateur(String nomUtilisateur) {
        this.nomUtilisateur = nomUtilisateur;
    }

    public String getMotDePasse() {
        return motDePasse;
    }

    public void setMotDePasse(String motDePasse) {
        this.motDePasse = motDePasse;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getPrenom() {
        return prenom;
    }

    public void setPrenom(String prenom) {
        this.prenom = prenom;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getTelephone() {
        return telephone;
    }

    public void setTelephone(String telephone) {
        this.telephone = telephone;
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }

    public StatutUtilisateur getStatut() {
        return statut;
    }

    public void setStatut(StatutUtilisateur statut) {
        this.statut = statut;
    }

    public LocalDateTime getDateCreation() {
        return dateCreation;
    }

    public void setDateCreation(LocalDateTime dateCreation) {
        this.dateCreation = dateCreation;
    }

    public LocalDateTime getDerniereConnexion() {
        return derniereConnexion;
    }

    public void setDerniereConnexion(LocalDateTime derniereConnexion) {
        this.derniereConnexion = derniereConnexion;
    }

    // ----- Utilitaires -----

    public String getNomComplet() {
        return prenom + " " + nom;
    }

    public boolean peutSeConnecter() {
        return statut.peutSeConnecter();
    }

    public boolean verifierMotDePasse(String motDePasse) {
        return this.motDePasse.equals(motDePasse);
    }

    public void enregistrerConnexion() {
        this.derniereConnexion = LocalDateTime.now();
    }

    @Override
    public String toString() {
        return "Utilisateur{" +
                "idUtilisateur=" + idUtilisateur +
                ", nomUtilisateur='" + nomUtilisateur + '\'' +
                ", nom='" + nom + '\'' +
                ", prenom='" + prenom + '\'' +
                ", email='" + email + '\'' +
                ", role=" + role +
                ", statut=" + statut +
                '}';
    }

    /**
     * Vérifie que les données essentielles de l'utilisateur sont valides
     */
    public boolean valider() {
        if (nomUtilisateur == null || nomUtilisateur.trim().isEmpty() || nomUtilisateur.length() < 3)
            return false;
        if (motDePasse == null || motDePasse.length() < 6)
            return false;
        if (nom == null || nom.trim().isEmpty())
            return false;
        if (prenom == null || prenom.trim().isEmpty())
            return false;
        if (email == null || !email.contains("@") || !email.contains("."))
            return false;

        return true;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (!(o instanceof Utilisateur))
            return false;
        Utilisateur that = (Utilisateur) o;
        return Objects.equals(nomUtilisateur, that.nomUtilisateur);
    }

    @Override
    public int hashCode() {
        return Objects.hash(nomUtilisateur);
    }
}
