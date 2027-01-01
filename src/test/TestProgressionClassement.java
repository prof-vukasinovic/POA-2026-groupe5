package test;

import java.util.List;

import scores.GestionScores;
import scores.Score;
import utilisateurs.ProfilUtilisateur;

public class TestProgressionClassement {

    // Méthode permettant de vérifier une condition
    private static void verifier(
            boolean condition,
            String description) {

        if (!condition) {

            throw new AssertionError(description);
        }

        System.out.println("OK : " + description);
    }

    // Création d'un score de QCM
    private static Score qcm(
            int profil,
            int niveau,
            int bonnes,
            int total) {

        return new Score(
                profil,
                bonnes,
                total,
                niveau,
                GestionScores.TYPE_QCM,
                "niveau-" + niveau
        );
    }

    public static void main(String[] args) {

        GestionScores scores = new GestionScores();

        List<Integer> niveaux = List.of(1, 2, 3);


        // ===============================================
        // TEST 1 : ACCESSIBILITÉ DES NIVEAUX
        // ===============================================

        System.out.println("\n=== TEST DES NIVEAUX ===");

        verifier(
                scores.niveauAccessible(1, 1, niveaux),
                "Premier niveau accessible"
        );

        verifier(
                !scores.niveauAccessible(1, 2, niveaux),
                "Deuxième niveau verrouillé"
        );

        // Résultat de 50 %
        scores.ajouterScore(qcm(1, 1, 2, 4));

        verifier(
                !scores.niveauAccessible(1, 2, niveaux),
                "50 % ne débloque pas le niveau"
        );

        // Résultat de 75 %
        scores.ajouterScore(qcm(1, 1, 3, 4));

        verifier(
                scores.niveauAccessible(1, 2, niveaux),
                "75 % débloque le niveau suivant"
        );

        verifier(
                !scores.niveauAccessible(1, 3, niveaux),
                "Impossible de sauter le niveau 2"
        );

        verifier(
                !scores.niveauAccessible(2, 2, niveaux),
                "Progression indépendante par profil"
        );


        // ===============================================
        // TEST 2 : EXERCICES REJOUÉS
        // ===============================================

        System.out.println("\n=== TEST DES REJEUX ===");

        verifier(
                scores.getPointsClassement(1) == 3,
                "Seul le meilleur score compte"
        );

        // Tentatives inférieures ou identiques
        scores.ajouterScore(qcm(1, 1, 2, 4));
        scores.ajouterScore(qcm(1, 1, 3, 4));

        verifier(
                scores.getPointsClassement(1) == 3,
                "Les rejeux identiques ou inférieurs "
                + "ne rapportent pas de points supplémentaires"
        );

        // Amélioration du résultat
        scores.ajouterScore(qcm(1, 1, 4, 4));

        verifier(
                scores.getPointsClassement(1) == 4,
                "Un meilleur rejeu apporte seulement "
                + "la différence"
        );

        verifier(
                scores.getNombreQCM(1) == 5,
                "L'historique conserve les cinq tentatives"
        );

        // Réussite du niveau 2
        scores.ajouterScore(qcm(1, 2, 3, 4));

        verifier(
                scores.niveauAccessible(1, 3, niveaux),
                "Niveau 3 débloqué après réussite du niveau 2"
        );

        verifier(
                scores.getPointsClassement(1) == 7,
                "Les activités distinctes cumulent leurs points"
        );


        // ===============================================
        // TEST 3 : AUTRES TYPES D'EXERCICES
        // ===============================================

        System.out.println("\n=== AUTRES EXERCICES ===");

        scores.ajouterScore(
                new Score(1, 1, 1, 1, "TROU", "trou-1"));

        scores.ajouterScore(
                new Score(1, 1, 1, 1, "TROU", "trou-1"));

        verifier(
                scores.getPointsClassement(1) == 8,
                "Même règle pour un autre type d'exercice"
        );

        // Vérification d'un ancien score
        scores.ajouterScore(new Score(1, 10, 10));

        verifier(
                scores.getPointsClassement(1) == 8,
                "Ancien score sans identifiant non compté"
        );


        // ===============================================
        // TEST 4 : CLASSEMENT ET ÉGALITÉS
        // ===============================================

        System.out.println("\n=== TEST DU CLASSEMENT ===");

        scores.ajouterScore(qcm(2, 1, 8, 8));

        scores.ajouterScore(qcm(3, 1, 1, 4));

        List<ProfilUtilisateur> profils = List.of(

                new ProfilUtilisateur(
                        1, "Kevin", "test1".toCharArray()),

                new ProfilUtilisateur(
                        2, "Anass", "test2".toCharArray()),

                new ProfilUtilisateur(
                        3, "Ziyad", "test3".toCharArray())
        );

        List<GestionScores.EntreeClassement> classement =
                scores.getClassement(profils);

        // Affichage du classement
        for (GestionScores.EntreeClassement ligne
                : classement) {

            System.out.println(
                    ligne.rang()
                    + " - "
                    + ligne.pseudo()
                    + " : "
                    + ligne.points()
                    + " points"
            );
        }

        verifier(
                classement.get(0).rang() == 1
                && classement.get(1).rang() == 1
                && classement.get(2).rang() == 3,

                "Gestion des ex æquo : 1, 1, 3"
        );

        verifier(
                classement.get(0).pseudo().equals("Anass"),
                "Ordre alphabétique des ex æquo"
        );


        // ===============================================
        // TEST 5 : SUPPRESSION D'UN PROFIL
        // ===============================================

        System.out.println("\n=== TEST SUPPRESSION ===");

        scores.supprimerScoresProfil(1);

        verifier(
                scores.getPointsClassement(1) == 0,
                "Suppression des scores d'un profil"
        );

        verifier(
                scores.getPointsClassement(2) == 8,
                "Les scores des autres profils sont conservés"
        );

        System.out.println("\nTous les tests sont réussis.");
    }
}