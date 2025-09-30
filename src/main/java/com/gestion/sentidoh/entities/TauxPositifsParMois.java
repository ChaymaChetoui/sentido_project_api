package com.gestion.sentidoh.entities;


import jakarta.persistence.*;
import java.time.Month;

@Entity
@Table(name = "taux_positifs_par_mois")
public class TauxPositifsParMois {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    private Month mois;

    private int annee;

    private long totalAvis;

    private long avisPositifs;

    private double taux; 
    public TauxPositifsParMois() {
    }

    public TauxPositifsParMois(Month mois, int annee, long totalAvis, long avisPositifs, double taux) {
        this.mois = mois;
        this.annee = annee;
        this.totalAvis = totalAvis;
        this.avisPositifs = avisPositifs;
        this.taux = taux;
    }

    // --- Getters et Setters ---

    public Long getId() {
        return id;
    }

    public Month getMois() {
        return mois;
    }

    public void setMois(Month mois) {
        this.mois = mois;
    }

    public int getAnnee() {
        return annee;
    }

    public void setAnnee(int annee) {
        this.annee = annee;
    }

    public long getTotalAvis() {
        return totalAvis;
    }

    public void setTotalAvis(long totalAvis) {
        this.totalAvis = totalAvis;
    }

    public long getAvisPositifs() {
        return avisPositifs;
    }

    public void setAvisPositifs(long avisPositifs) {
        this.avisPositifs = avisPositifs;
    }

    public double getTaux() {
        return taux;
    }

    public void setTaux(double taux) {
        this.taux = taux;
    }
}
