package application;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import utilisateurs.ProfilUtilisateur;
import scores.Score;
import sauvegarde.SauvegardeJSON;

public class TestGestionApplication2 {

    public static void main(String[] args) throws IOException {

        System.out.println("=== TEST PROFILS ET SCORES ===");

        // Création d'un fichier temporaire
        Path fichierTest =
                Files.createTempFile("test_gestion_", ".json");

        try {

            GestionApplication app =
                    new GestionApplication(
                            new SauvegardeJSON(fichierTest.toString()));

            // ==================================
            // TEST 1 : CREATION DES PROFILS
            // ==================================

            ProfilUtilisateur profil1 =
                    app.getGestionProfils().creerProfil(
                            "Kevintest", "1234".toCharArray());

            ProfilUtilisateur profil2 =
                    app.getGestionProfils().creerProfil(
                            "Anastest", "5678".toCharArray());

            ProfilUtilisateur profil3 =
                    app.getGestionProfils().creerProfil(
                            "Ziyadtest", "abcd".toCharArray());

            verifier(
                    app.getGestionProfils().getProfils().size() == 3,
                    "Creation de trois profils");

            verifier(
                    profil1.getId() != profil2.getId()
                    && profil1.getId() != profil3.getId()
                    && profil2.getId() != profil3.getId(),
                    "Identifiants uniques");

            // ==================================
            // TEST 2 : VALIDATION DES CHAMPS
            // ==================================

            verifierException(
                    () -> app.getGestionProfils()
                            .creerProfil("", "1234".toCharArray()),
                    "Refus d'un pseudo vide");

            verifierException(
                    () -> app.getGestionProfils()
                            .creerProfil("   ", "1234".toCharArray()),
                    "Refus d'un pseudo compose d'espaces");

            verifierException(
                    () -> app.getGestionProfils()
                            .creerProfil("Utilisateur", "123".toCharArray()),
                    "Refus d'un mot de passe trop court");

            verifierException(
                    () -> app.getGestionProfils()
                            .creerProfil("Utilisateur", new char[0]),
                    "Refus d'un mot de passe vide");

            verifierException(
                    () -> app.getGestionProfils()
                            .creerProfil("Kevintest", "9999".toCharArray()),
                    "Refus d'un pseudo deja utilise");

            verifierException(
                    () -> app.getGestionProfils()
                            .creerProfil("KEVINTEST", "9999".toCharArray()),
                    "Refus d'un doublon en majuscules");

            // ==================================
            // TEST 3 : CONNEXION
            // ==================================

            verifier(
                    !app.getGestionProfils().connecterProfil(
                            "Kevintest", "0000".toCharArray()),
                    "Refus d'un mauvais mot de passe");

            verifier(
                    !app.getGestionProfils().connecterProfil(
                            "Inconnu", "1234".toCharArray()),
                    "Refus d'un utilisateur inconnu");

            verifier(
                    app.getGestionProfils().connecterProfil(
                            "Kevintest", "1234".toCharArray()),
                    "Connexion reussie");

            verifier(
                    app.getGestionProfils().getProfilActuel() == profil1,
                    "Profil connecte correctement selectionne");

            // ==================================
            // TEST 4 : DECONNEXION
            // ==================================

            app.getGestionProfils().deconnecterProfil();

            verifier(
                    app.getGestionProfils().getProfilActuel() == null,
                    "Deconnexion reussie");

            // ==================================
            // TEST 5 : GESTION DES SCORES
            // ==================================

            app.getGestionScores().ajouterScore(
                    new Score(profil1.getId(), 8, 10));

            app.getGestionScores().ajouterScore(
                    new Score(profil1.getId(), 6, 10));

            app.getGestionScores().ajouterScore(
                    new Score(profil2.getId(), 9, 10));

            verifier(
                    app.getGestionScores()
                            .getNombreQCM(profil1.getId()) == 2,
                    "Kevin a realise deux QCM");

            verifier(
                    app.getGestionScores()
                            .getTotalBonnesReponses(profil1.getId()) == 14,
                    "Kevin a obtenu 14 bonnes reponses");

            verifier(
                    Math.abs(app.getGestionScores()
                            .getMoyenne(profil1.getId())
                            - 70.0) < 0.000001,
                    "Moyenne de Kevin egale a 70%");

            verifier(
                    Math.abs(app.getGestionScores()
                            .getMoyenne(profil2.getId())
                            - 90.0) < 0.000001,
                    "Moyenne d'Anas egale a 90%");

            verifier(
                    app.getGestionScores()
                            .getNombreQCM(profil3.getId()) == 0,
                    "Ziyad n'a realise aucun QCM");

            verifier(
                    app.getGestionScores()
                            .getMoyenne(profil3.getId()) == 0.0,
                    "Moyenne nulle sans resultat");

            // ==================================
            // TEST 6 : SCORES INVALIDES
            // ==================================

            verifierException(
                    () -> new Score(profil1.getId(), -1, 10),
                    "Refus d'un score negatif");

            verifierException(
                    () -> new Score(profil1.getId(), 11, 10),
                    "Refus d'un score superieur au maximum");

            verifierException(
                    () -> new Score(profil1.getId(), 0, 0),
                    "Refus d'un QCM sans question");

            verifierException(
                    () -> app.getGestionScores().ajouterScore(null),
                    "Refus d'un score null");

            // ==================================
            // TEST 7 : SUPPRESSION D'UN PROFIL
            // ==================================

            app.getGestionProfils().connecterProfil(
                    "Kevintest", "1234".toCharArray());

            int idProfil = profil1.getId();

            verifier(
                    app.getGestionProfils().supprimerProfil(idProfil),
                    "Suppression du profil Kevin");

            app.getGestionScores()
                    .supprimerScoresProfil(idProfil);

            verifier(
                    app.getGestionProfils()
                            .rechercherProfil("Kevintest") == null,
                    "Profil Kevin introuvable apres suppression");

            verifier(
                    app.getGestionProfils().getProfilActuel() == null,
                    "Deconnexion apres suppression");

            verifier(
                    app.getGestionScores()
                            .getNombreQCM(idProfil) == 0,
                    "Suppression des scores de Kevin");

            verifier(
                    app.getGestionScores()
                            .getNombreQCM(profil2.getId()) == 1,
                    "Conservation des scores d'Anas");

            // ==================================
            // TEST 8 : PERSISTANCE DE LA SUPPRESSION
            // ==================================

            app.sauvegarderDonnees();

            GestionApplication appRechargee =
                    new GestionApplication(
                            new SauvegardeJSON(fichierTest.toString()));

            verifier(
                    appRechargee.getGestionProfils()
                            .getProfils().size() == 2,
                    "Conservation des deux profils restants");

            verifier(
                    appRechargee.getGestionProfils()
                            .rechercherProfil("Kevintest") == null,
                    "Suppression conservee apres redemarrage");

            verifier(
                    appRechargee.getGestionScores()
                            .getTousLesScores().size() == 1,
                    "Suppression des scores conservee");

            System.out.println("\nTOUS LES TESTS SONT REUSSIS !");

        } finally {

            // Nettoyage du fichier temporaire
            Files.deleteIfExists(fichierTest);
        }
    }

    // Vérifier qu'une condition est vraie
    private static void verifier(
            boolean condition, String description) {

        if (!condition) {

            throw new AssertionError("[ECHEC] " + description);
        }

        System.out.println("[OK] " + description);
    }

    // Vérifier qu'une opération invalide déclenche une exception
    private static void verifierException(
            Runnable action, String description) {

        try {

            action.run();

        } catch (IllegalArgumentException e) {

            System.out.println("[OK] " + description);

            return;
        }

        throw new AssertionError(
                "[ECHEC] Exception attendue : " + description);
    }
}