package com.example.retraite.service;

import com.example.retraite.model.DonneesRetraite;
import org.springframework.stereotype.Service;
import java.time.LocalDate;

@Service
public class RetraiteService {

    // Plafond ressources réversion 2025 (Personne seule)
    private static final double PLAFOND_RESSOURCES_REVERSION = 24710.40;

    public int getTrimestresRequis(LocalDate dateNaissance) {
        if (dateNaissance == null) return 172;
        int annee = dateNaissance.getYear();
        if (annee < 1961) return 167;
        if (annee == 1961) return dateNaissance.getMonthValue() < 9 ? 168 : 169;
        if (annee == 1962) return 169;
        if (annee == 1963) return 170;
        if (annee == 1964) return 171;
        return 172; // 1965+
    }

    public double getAgeLegalDepart(LocalDate dateNaissance) {
        if (dateNaissance == null) return 64.0;
        int annee = dateNaissance.getYear();
        if (annee < 1961) return 62.0;
        if (annee == 1961) return dateNaissance.getMonthValue() < 9 ? 62.0 : 62.25;
        if (annee == 1962) return 62.5;
        if (annee == 1963) return 62.75;
        if (annee == 1964) return 63.0;
        if (annee == 1965) return 63.25;
        if (annee == 1966) return 63.5;
        if (annee == 1967) return 63.75;
        return 64.0;
    }

    public boolean isCarriereLongue(int nbTrimJeune) {
        return nbTrimJeune >= 5;
    }

    public double calculerRetraite(DonneesRetraite data) {
        int ageActuel = data.calculerAge();
        int trimestresRequis = getTrimestresRequis(data.getDateNaissance());
        double ageLegal = getAgeLegalDepart(data.getDateNaissance());

        // 1. Trimestres
        int trimestresEnfants = data.getNbEnfant() * 8;
        int trimestresTotal = data.getTrimestresAcquis() + trimestresEnfants;

        // 2. Éligibilité Départ
        boolean isHandicapEligible = data.getTauxIncapacite() >= 50;
        boolean peutPartirHandicap = isHandicapEligible && ageActuel >= 55;
        boolean peutPartirCarriereLongue = isCarriereLongue(data.getNbTrimJeune()) && ageActuel >= 60;
        boolean peutPartirAgeLegal = ageActuel >= ageLegal;

        if (!peutPartirAgeLegal && !peutPartirCarriereLongue && !peutPartirHandicap) {
            return 0.0;
        }

        // 3. Taux (Décote / Taux Plein)
        double taux = 0.50;
        boolean tauxPleinAutomatique = (ageActuel >= 67) || (trimestresTotal >= trimestresRequis) || isHandicapEligible;

        if (!tauxPleinAutomatique) {
            int trimestresManquants = trimestresRequis - trimestresTotal;
            double reduction = trimestresManquants * 0.00625;
            taux = taux - reduction;
            if (taux < 0.375) taux = 0.375;
        }

        // 4. Pension de Base (Proratisation)
        double ratioDuree = (double) Math.min(trimestresTotal, trimestresRequis) / trimestresRequis;
        double pensionBase = data.getRevenuAnnuelBrut() * taux * ratioDuree;

        // --- CORRECTION : MAJORATION HANDICAP AVEC PLAFONNEMENT ---
        if (isHandicapEligible && data.getTrimestresHandicap() > 0) {
            // Ratio : Trimestres Handicap / Durée Totale Validée
            double ratioHandicap = (double) data.getTrimestresHandicap() / trimestresTotal;
            if (ratioHandicap > 1.0) ratioHandicap = 1.0;

            double coefficientMajoration = (1.0 / 3.0) * ratioHandicap;
            double pensionMajoree = pensionBase * (1 + coefficientMajoration);

            // PLAFOND : La pension ne peut pas dépasser ce qu'on aurait eu avec une carrière complète
            // (SAM * Taux Plein 50%)
            double plafondMax = data.getRevenuAnnuelBrut() * 0.50;

            if (pensionMajoree > plafondMax) {
                pensionBase = plafondMax; // Écrêtement
            } else {
                pensionBase = pensionMajoree;
            }
        }

        // 5. Surcote (Après écrêtement handicap, la surcote peut s'ajouter au-delà)
        if (trimestresTotal > trimestresRequis && ageActuel >= ageLegal) {
            int trimestresSup = trimestresTotal - trimestresRequis;
            double coefficientSurcote = trimestresSup * 0.0125;
            pensionBase = pensionBase * (1 + coefficientSurcote);
        }

        // 6. Majoration Enfants (S'applique sur le tout)
        if (data.getNbEnfant() >= 3) {
            pensionBase = pensionBase * 1.10;
        }

        // 7. Net (Prélèvements)
        double pensionNette = pensionBase - (pensionBase * 0.091);

        // 8. Réversion
        if (data.isDemandeReversion()) {
            if (data.getRessourcesPersonnelles() < PLAFOND_RESSOURCES_REVERSION) {
                double montantReversion = data.getRetraiteBaseDefunt() * 0.54;
                pensionNette += montantReversion;
            }
        }

        return Math.max(0, pensionNette);
    }
}