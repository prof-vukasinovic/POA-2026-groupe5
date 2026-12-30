package application;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import utilisateurs.ProfilUtilisateur;
import scores.Score;
import sauvegarde.SauvegardeJSON;

public class TestGestionApplication {

    public static void main(String[] args) throws IOException {

        System.out.println("=== TEST SAUVEGARDE ET RECHARGEMENT ===");

        // Création d'un fichier JSON temporaire
        Path fichierTest =
                Files.createTempFile("test_rechargement_", ".json");

        try {

            // Création de l'application de test
            GestionApplication app = new GestionApplication(
                    new SauvegardeJSON(fichierTest.toString()));

            // Création de trois utilisateurs fictifs
            ProfilUtilisateur kevin =
                    app.getGestionProfils().creerProfil(
                            "Kevin", "1234".toCharArray());

            ProfilUtilisateur anas =
                    app.getGestionProfils().creerProfil(
                            "Anas", "5678".toCharArray());

            ProfilUtilisateur ziyad =
                    app.getGestionProfils().creerProfil(
                            "Ziyad", "abcd".toCharArray());

            // Création des scores
            Score scoreKevin =
                    new Score(kevin.getId(), 8, 10);

            app.getGestionScores().ajouterScore(scoreKevin);

            app.getGestionScores().ajouterScore(
                    new Score(anas.getId(), 6, 10));

            app.getGestionScores().ajouterScore(
                    new Score(ziyad.getId(), 10, 10));

            // Sauvegarde des données
            app.sauvegarderDonnees();

            // Simulation du redémarrage de l'application
            GestionApplication appRechargee =
                    new GestionApplication(
                            new SauvegardeJSON(fichierTest.toString()));

            // Vérification du nombre de profils
            verifier(
                    appRechargee.getGestionProfils()
                            .getProfils().size() == 3,
                    "Rechargement des trois profils");

            // Vérification du nombre de scores
            verifier(
                    appRechargee.getGestionScores()
                            .getTousLesScores().size() == 3,
                    "Rechargement des trois scores");

            // Vérification du profil Kevin
            ProfilUtilisateur kevinRecharge =
                    appRechargee.getGestionProfils()
                            .rechercherProfil("Kevin");

            verifier(
                    kevinRecharge != null,
                    "Profil Kevin retrouvé");

            // Vérification de l'identifiant
            verifier(
                    kevinRecharge.getId() == kevin.getId(),
                    "Conservation de l'identifiant");

            // Vérification de la connexion après redémarrage
            verifier(
                    appRechargee.getGestionProfils()
                            .connecterProfil(
                                    "Kevin",
                                    "1234".toCharArray()),
                    "Connexion après rechargement");

            // Vérification d'un mot de passe incorrect
            verifier(
                    !kevinRecharge.verifierMotDePasse(
                            "0000".toCharArray()),
                    "Refus d'un mauvais mot de passe");

            // Vérification des scores
            verifier(
                    appRechargee.getGestionScores()
                            .getNombreQCM(kevinRecharge.getId()) == 1,
                    "Conservation du nombre de QCM");

            // Vérification de la moyenne
            verifier(
                    Math.abs(appRechargee.getGestionScores()
                            .getMoyenne(kevinRecharge.getId())
                            - 80.0) < 0.000001,
                    "Conservation de la moyenne de Kevin");

            // Vérification de la date du score
            Score scoreRecharge =
                    appRechargee.getGestionScores()
                            .getScoresProfil(kevinRecharge.getId())
                            .get(0);

            verifier(
                    scoreRecharge.getDate().equals(scoreKevin.getDate()),
                    "Conservation de la date du score");

            System.out.println("\nTOUS LES TESTS SONT REUSSIS !");

        } finally {

            // Suppression du fichier temporaire
            Files.deleteIfExists(fichierTest);
        }
    }

    // Méthode de vérification des résultats
    private static void verifier(
            boolean condition, String description) {

        if (!condition) {

            throw new AssertionError("[ECHEC] " + description);
        }

        System.out.println("[OK] " + description);
    }
}