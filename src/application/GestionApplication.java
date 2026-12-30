package application;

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

    // MODIFICATION : constructeur normal de l'application
    public GestionApplication() {

        this(new SauvegardeJSON());
    }

    // AJOUT : constructeur permettant de personnaliser la sauvegarde
    // Utilisé notamment pour les tests avec un fichier JSON temporaire
    public GestionApplication(SauvegardeJSON sauvegarde) {

        gestionProfils = new GestionProfils();

        gestionScores = new GestionScores();

        // MODIFICATION : utiliser la sauvegarde reçue en paramètre
        this.sauvegarde = sauvegarde;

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