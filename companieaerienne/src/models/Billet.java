package src.models;

import java.time.LocalDate;
import java.util.Objects;

public class Billet {
    private Integer numBillet;
    private Integer idPassager;
    private ClasseBillet classe;
    private Double tarif;
    private StatutBillet statut;
    private LocalDate dateEmission;
    private String numVol;
    private String numSiege;

    // Constructeur par défaut
    public Billet() {
        this.classe = ClasseBillet.ECONOMIQUE;
        this.statut = StatutBillet.RESERVE;
        this.dateEmission = LocalDate.now();
        this.tarif = 0.0;
    }

    // Constructeur paramétrique
    public Billet(Integer idPassager, ClasseBillet classe, Double tarif, StatutBillet statut,
            LocalDate dateEmission, String numVol, String numSiege) {
        this.idPassager = idPassager;
        this.classe = classe;
        this.tarif = tarif;
        this.statut = statut;
        this.dateEmission = dateEmission;
        this.numVol = numVol;
        this.numSiege = numSiege;
    }

    // Constructeur complet avec ID
    public Billet(Integer numBillet, Integer idPassager, ClasseBillet classe, Double tarif,
            StatutBillet statut, LocalDate dateEmission, String numVol, String numSiege) {
        this(idPassager, classe, tarif, statut, dateEmission, numVol, numSiege);
        this.numBillet = numBillet;
    }

    // Getters et Setters
    public Integer getNumBillet() {
        return numBillet;
    }

    public void setNumBillet(Integer numBillet) {
        this.numBillet = numBillet;
    }

    public Integer getIdPassager() {
        return idPassager;
    }

    public void setIdPassager(Integer idPassager) {
        this.idPassager = idPassager;
    }

    public ClasseBillet getClasse() {
        return classe;
    }

    public void setClasse(ClasseBillet classe) {
        this.classe = classe;
    }

    public Double getTarif() {
        return tarif;
    }

    public void setTarif(Double tarif) {
        this.tarif = tarif;
    }

    public StatutBillet getStatut() {
        return statut;
    }

    public void setStatut(StatutBillet statut) {
        this.statut = statut;
    }

    public LocalDate getDateEmission() {
        return dateEmission;
    }

    public void setDateEmission(LocalDate dateEmission) {
        this.dateEmission = dateEmission;
    }

    public String getNumVol() {
        return numVol;
    }

    public void setNumVol(String numVol) {
        this.numVol = numVol;
    }

    public String getNumSiege() {
        return numSiege;
    }

    public void setNumSiege(String numSiege) {
        this.numSiege = numSiege;
    }

    // Méthodes utilitaires
    @Override
    public String toString() {
        return "Billet{" +
                "numBillet=" + numBillet +
                ", idPassager=" + idPassager +
                ", classe=" + classe +
                ", tarif=" + tarif +
                ", statut=" + statut +
                ", dateEmission=" + dateEmission +
                ", numVol='" + numVol + '\'' +
                ", numSiege='" + numSiege + '\'' +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (o == null || getClass() != o.getClass())
            return false;
        Billet billet = (Billet) o;
        return Objects.equals(numBillet, billet.numBillet);
    }

    @Override
    public int hashCode() {
        return Objects.hash(numBillet);
    }

    /**
     * Validation des données du billet
     */
    public boolean valider() {
        if (idPassager == null || idPassager <= 0) {
            return false;
        }
        if (numVol == null || numVol.trim().isEmpty()) {
            return false;
        }
        if (tarif == null || tarif < 0) {
            return false;
        }
        if (dateEmission == null) {
            return false;
        }
        return true;
    }

    /**
     * Calculer le prix avec réduction éventuelle
     */
    public Double calculerPrixFinal(TypePassager typePassager) {
        double prixFinal = tarif;

        switch (typePassager) {
            case ENFANT:
                prixFinal *= 0.7; // 30% de réduction
                break;
            case BEBE:
                prixFinal *= 0.1; // 90% de réduction
                break;
            case SENIOR:
                prixFinal *= 0.85; // 15% de réduction
                break;
            default:
                break;
        }

        return prixFinal;
    }
}