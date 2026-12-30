package application;


import java.util.List;

import utilisateurs.ProfilUtilisateur;
import utilisateurs.GestionProfils;

import scores.Score;
import scores.GestionScores;

import sauvegarde.SauvegardeJSON;


public class GestionApplication {

    private GestionProfils gestionProfils;
    private GestionScores gestionScores;
    private SauvegardeJSON sauvegarde;
    
    private FenetrePrincipale fenetre;
    
    public GestionApplication() {

        gestionProfils = new GestionProfils();
        gestionScores = new GestionScores();
        sauvegarde = new SauvegardeJSON();
        
        // Chargement des données existantes
        chargerDonnees();
    }

    // Charger les données JSON
    private void chargerDonnees() {

        SauvegardeJSON.Donnees donnees = sauvegarde.charger();

        for (ProfilUtilisateur profil : donnees.getProfils()) {
            gestionProfils.ajouterProfil(profil);
        }

        for (Score score : donnees.getScores()) {
            gestionScores.ajouterScore(score);
        }
    }

    // Sauvegarder les données
    public void sauvegarderDonnees() {

        sauvegarde.sauvegarder(
            gestionProfils.getProfils(),
            gestionScores.getTousLesScores()
        );
    }

    public GestionProfils getGestionProfils() {
        return gestionProfils;
    }

    public GestionScores getGestionScores() {
        return gestionScores;
    }
    
    
    public FenetrePrincipale getFenetre() {
        return fenetre;
    }

    public void setFenetre(FenetrePrincipale fenetre) {
        this.fenetre = fenetre;
    }
}