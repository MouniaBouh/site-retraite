package com.example.retraite.controller;

import com.example.retraite.model.DonneesRetraite;
import com.example.retraite.service.RetraiteService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class RetraiteController {

    private final RetraiteService retraiteService;

    public RetraiteController(RetraiteService retraiteService) {
        this.retraiteService = retraiteService;
    }

    @GetMapping("/")
    public String showForm(Model model) {
        model.addAttribute("donnees", new DonneesRetraite());
        model.addAttribute("resultat", null);
        return "index";
    }

    @PostMapping("/calcul")
    public String calculer(@ModelAttribute DonneesRetraite donnees, Model model) {
        int trimestresRequis = retraiteService.getTrimestresRequis(donnees.getDateNaissance());
        double ageLegal = retraiteService.getAgeLegalDepart(donnees.getDateNaissance());
        double resultat = retraiteService.calculerRetraite(donnees);
        int trimestresTotal = donnees.getTrimestresAcquis() + (donnees.getNbEnfant() * 8);

        model.addAttribute("donnees", donnees);
        model.addAttribute("resultat", resultat);
        model.addAttribute("trimestresRequis", trimestresRequis);
        model.addAttribute("trimestresTotal", trimestresTotal);
        model.addAttribute("ageLegal", ageLegal);

        String message;
        if (resultat == 0) {
            if (donnees.getTauxIncapacite() >= 50) {
                message = "Départ anticipé handicap : condition d'âge (55 ans) non atteinte.";
            } else if (retraiteService.isCarriereLongue(donnees.getNbTrimJeune())) {
                message = "Carrière longue : condition d'âge (60 ans) non atteinte.";
            } else {
                message = "Âge légal de départ (" + ageLegal + " ans) non atteint.";
            }
        } else {
            message = "Estimation annuelle nette (avec éventuelles majorations et plafonds appliqués).";
        }
        model.addAttribute("message", message);

        return "index";
    }
}