package com.example.retraite.model;

public class ReversionForm {

    // Montant annuel de la retraite de base du défunt
    private double retraiteBaseDefunt;

    // Les conditions de ressources sont-elles remplies ?
    private boolean conditionsRessourcesOk;

    public double getRetraiteBaseDefunt() {
        return retraiteBaseDefunt;
    }

    public void setRetraiteBaseDefunt(double retraiteBaseDefunt) {
        this.retraiteBaseDefunt = retraiteBaseDefunt;
    }

    public boolean isConditionsRessourcesOk() {
        return conditionsRessourcesOk;
    }

    public void setConditionsRessourcesOk(boolean conditionsRessourcesOk) {
        this.conditionsRessourcesOk = conditionsRessourcesOk;
    }
}
