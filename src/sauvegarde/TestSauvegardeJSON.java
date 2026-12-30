package sauvegarde;

import java.util.List;

// AJOUT : gestion d'un fichier JSON temporaire
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import scores.Score;
import utilisateurs.ProfilUtilisateur;

public class TestSauvegardeJSON {

    // MODIFICATION : gestion des exceptions liées au fichier temporaire
    public static void main(String[] args) throws IOException {

        System.out.println("=== TEST SAUVEGARDE JSON ===");

        // AJOUT : création d'un fichier temporaire indépendant
        // pour ne pas modifier les données réelles de l'application
        Path fichierTest =
                Files.createTempFile("test_sauvegarde_", ".json");

        try {

            // MODIFICATION : création d'un profil avec un mot de passe
            ProfilUtilisateur profil =
                    new ProfilUtilisateur(
                            1, "Kevin", "1234".toCharArray());

            // Création d'un score
            Score score = new Score(1, 8, 10);

            // MODIFICATION : utiliser le fichier temporaire
            SauvegardeJSON sauvegarde =
                    new SauvegardeJSON(fichierTest.toString());

            // Enregistrement
            sauvegarde.sauvegarder(
                    List.of(profil),
                    List.of(score)
            );

            // Chargement
            SauvegardeJSON.Donnees donnees =
                    sauvegarde.charger();

            // Affichage des résultats
            System.out.println(
                    "Nombre de profils : "
                    + donnees.getProfils().size());

            System.out.println(
                    "Nombre de scores : "
                    + donnees.getScores().size());

            // AJOUT : vérifier que les données ont été rechargées
            verifier(
                    donnees.getProfils().size() == 1,
                    "Nombre de profils correct");

            verifier(
                    donnees.getScores().size() == 1,
                    "Nombre de scores correct");

            // AJOUT : récupérer les objets sauvegardés
            ProfilUtilisateur profilCharge =
                    donnees.getProfils().get(0);

            Score scoreCharge =
                    donnees.getScores().get(0);

            // AJOUT : vérifier les informations du profil
            verifier(
                    profilCharge.getId() == profil.getId(),
                    "Identifiant conserve");

            verifier(
                    profilCharge.getPseudo().equals(profil.getPseudo()),
                    "Pseudonyme conserve");

            verifier(
                    profilCharge.verifierMotDePasse(
                            "1234".toCharArray()),
                    "Mot de passe conserve");

            verifier(
                    !profilCharge.verifierMotDePasse(
                            "0000".toCharArray()),
                    "Mot de passe incorrect refuse");

            // AJOUT : vérifier que le score est associé au bon profil
            verifier(
                    scoreCharge.getIdProfil() == profilCharge.getId(),
                    "Association du score au bon profil");

            // AJOUT : vérifier les informations du score
            verifier(
                    scoreCharge.getBonnesReponses() == 8,
                    "Nombre de bonnes reponses conserve");

            verifier(
                    scoreCharge.getNombreQuestions() == 10,
                    "Nombre de questions conserve");

            verifier(
                    Math.abs(scoreCharge.getPourcentage()
                            - 80.0) < 0.000001,
                    "Pourcentage correct");

            // AJOUT : vérifier la sérialisation des LocalDateTime
            verifier(
                    scoreCharge.getDate().equals(score.getDate()),
                    "Date du score conservee");

            System.out.println(
                    "\nTOUS LES TESTS JSON SONT REUSSIS !");

        } finally {

            // AJOUT : supprimer le fichier temporaire après le test
            Files.deleteIfExists(fichierTest);
        }
    }

    // AJOUT : méthode permettant de vérifier chaque résultat
    private static void verifier(
            boolean condition, String description) {

        if (!condition) {

            throw new AssertionError("[ECHEC] " + description);
        }

        System.out.println("[OK] " + description);
    }
}