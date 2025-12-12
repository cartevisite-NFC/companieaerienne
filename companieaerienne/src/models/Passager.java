package src.models;

import java.time.LocalDate;
import java.util.Objects;

public class Passager {
    private Integer idPassager;
    private String nom;
    private String prenom;
    private LocalDate dateNaissance;
    private String numPasseport;
    private Nationalite nationalite;
    private TypePassager typePassager;
    private Genre genre;
    private String email;
    private String telephone;

    // Constructeur par défaut
    public Passager() {
        this.dateNaissance = LocalDate.now();
        this.nationalite = Nationalite.MAROCAINE;
        this.typePassager = TypePassager.ADULTE;
        this.genre = Genre.MASCULIN;
    }

    // Constructeur paramétrique
    public Passager(String nom, String prenom, LocalDate dateNaissance, String numPasseport,
            Nationalite nationalite, TypePassager typePassager, Genre genre,
            String email, String telephone) {
        this.nom = nom;
        this.prenom = prenom;
        this.dateNaissance = dateNaissance;
        this.numPasseport = numPasseport;
        this.nationalite = nationalite;
        this.typePassager = typePassager;
        this.genre = genre;
        this.email = email;
        this.telephone = telephone;
    }

    // Constructeur complet avec ID
    public Passager(Integer idPassager, String nom, String prenom, LocalDate dateNaissance,
            String numPasseport, Nationalite nationalite, TypePassager typePassager,
            Genre genre, String email, String telephone) {
        this(nom, prenom, dateNaissance, numPasseport, nationalite, typePassager, genre, email, telephone);
        this.idPassager = idPassager;
    }

    // Getters et Setters
    public Integer getIdPassager() {
        return idPassager;
    }

    public void setIdPassager(Integer idPassager) {
        this.idPassager = idPassager;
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

    public LocalDate getDateNaissance() {
        return dateNaissance;
    }

    public void setDateNaissance(LocalDate dateNaissance) {
        this.dateNaissance = dateNaissance;
    }

    public String getNumPasseport() {
        return numPasseport;
    }

    public void setNumPasseport(String numPasseport) {
        this.numPasseport = numPasseport;
    }

    public Nationalite getNationalite() {
        return nationalite;
    }

    public void setNationalite(Nationalite nationalite) {
        this.nationalite = nationalite;
    }

    public TypePassager getTypePassager() {
        return typePassager;
    }

    public void setTypePassager(TypePassager typePassager) {
        this.typePassager = typePassager;
    }

    public Genre getGenre() {
        return genre;
    }

    public void setGenre(Genre genre) {
        this.genre = genre;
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

    // Méthodes utilitaires
    @Override
    public String toString() {
        return "Passager{" +
                "idPassager=" + idPassager +
                ", nom='" + nom + '\'' +
                ", prenom='" + prenom + '\'' +
                ", dateNaissance=" + dateNaissance +
                ", numPasseport='" + numPasseport + '\'' +
                ", nationalite=" + nationalite +
                ", typePassager=" + typePassager +
                ", genre=" + genre +
                ", email='" + email + '\'' +
                ", telephone='" + telephone + '\'' +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (o == null || getClass() != o.getClass())
            return false;
        Passager passager = (Passager) o;
        return Objects.equals(numPasseport, passager.numPasseport);
    }

    @Override
    public int hashCode() {
        return Objects.hash(numPasseport);
    }

    /**
     * Validation des données du passager
     */
    public boolean valider() {
        if (nom == null || nom.trim().isEmpty()) {
            return false;
        }
        if (prenom == null || prenom.trim().isEmpty()) {
            return false;
        }
        if (numPasseport == null || numPasseport.trim().isEmpty()) {
            return false;
        }
        if (dateNaissance == null || dateNaissance.isAfter(LocalDate.now())) {
            return false;
        }
        return true;
    }

    /**
     * Obtenir le nom complet
     */
    public String getNomComplet() {
        return prenom + " " + nom;
    }
}