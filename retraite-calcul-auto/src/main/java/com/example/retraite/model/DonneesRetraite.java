package com.example.retraite.model;

import java.time.LocalDate;
import java.time.Period;

public class DonneesRetraite {
    // --- Données Personnelles ---
    private LocalDate dateNaissance;
    private int nbEnfant;

    // --- Données Carrière ---
    private int trimestresAcquis; // Total cotisé
    private double revenuAnnuelBrut; // SAM
    private int nbTrimJeune; // Carrière longue

    // --- Données Handicap ---
    private int tauxIncapacite; // Doit être >= 50%
    private int trimestresHandicap; // Durée cotisée AVEC le handicap

    // --- Données Réversion ---
    private boolean demandeReversion;
    private double retraiteBaseDefunt;
    private double ressourcesPersonnelles;

    public DonneesRetraite() {
    }

    // --- Getters et Setters ---
    public LocalDate getDateNaissance() { return dateNaissance; }
    public void setDateNaissance(LocalDate dateNaissance) { this.dateNaissance = dateNaissance; }

    public int getNbEnfant() { return nbEnfant; }
    public void setNbEnfant(int nbEnfant) { this.nbEnfant = nbEnfant; }

    public int getTrimestresAcquis() { return trimestresAcquis; }
    public void setTrimestresAcquis(int trimestresAcquis) { this.trimestresAcquis = trimestresAcquis; }

    public double getRevenuAnnuelBrut() { return revenuAnnuelBrut; }
    public void setRevenuAnnuelBrut(double revenuAnnuelBrut) { this.revenuAnnuelBrut = revenuAnnuelBrut; }

    public int getNbTrimJeune() { return nbTrimJeune; }
    public void setNbTrimJeune(int nbTrimJeune) { this.nbTrimJeune = nbTrimJeune; }

    public int getTauxIncapacite() { return tauxIncapacite; }
    public void setTauxIncapacite(int tauxIncapacite) { this.tauxIncapacite = tauxIncapacite; }

    public int getTrimestresHandicap() { return trimestresHandicap; }
    public void setTrimestresHandicap(int trimestresHandicap) { this.trimestresHandicap = trimestresHandicap; }

    public boolean isDemandeReversion() { return demandeReversion; }
    public void setDemandeReversion(boolean demandeReversion) { this.demandeReversion = demandeReversion; }

    public double getRetraiteBaseDefunt() { return retraiteBaseDefunt; }
    public void setRetraiteBaseDefunt(double retraiteBaseDefunt) { this.retraiteBaseDefunt = retraiteBaseDefunt; }

    public double getRessourcesPersonnelles() { return ressourcesPersonnelles; }
    public void setRessourcesPersonnelles(double ressourcesPersonnelles) { this.ressourcesPersonnelles = ressourcesPersonnelles; }

    public int calculerAge() {
        if (dateNaissance == null) return 0;
        return Period.between(dateNaissance, LocalDate.now()).getYears();
    }
}