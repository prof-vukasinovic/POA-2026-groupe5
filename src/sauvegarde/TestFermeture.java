package sauvegarde;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import java.util.ArrayList;
import java.util.List;

import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.SwingUtilities;

import scores.Score;
import utilisateurs.ProfilUtilisateur;

public class TestFermeture {

    public static void main(String[] args) {

        // AJOUT : création de l'interface dans le thread Swing
        SwingUtilities.invokeLater(() -> {

            try {

                ouvrirFenetre();

            } catch (IOException e) {

                throw new IllegalStateException(
                        "Impossible de creer le fichier de test.", e);
            }
        });
    }

    // MODIFICATION : création de la fenêtre dans une méthode
    private static void ouvrirFenetre() throws IOException {

        // AJOUT : fichier temporaire indépendant de donnees.json
        Path fichierTest =
                Files.createTempFile("test_fermeture_", ".json");

        // MODIFICATION : création du profil avec un mot de passe
        ProfilUtilisateur profil =
                new ProfilUtilisateur(
                        1, "Kevin", "1234".toCharArray());

        Score score = new Score(1, 8, 10);

        List<ProfilUtilisateur> profils = new ArrayList<>();
        List<Score> scores = new ArrayList<>();

        profils.add(profil);
        scores.add(score);

        // MODIFICATION : sauvegarde dans le fichier temporaire
        SauvegardeJSON sauvegarde =
                new SauvegardeJSON(fichierTest.toString());

        // Création de la fenêtre
        JFrame fenetre = new JFrame("Test sauvegarde JSON");

        fenetre.setSize(400, 200);

        fenetre.setDefaultCloseOperation(
                JFrame.DO_NOTHING_ON_CLOSE);

        // AJOUT : expliquer comment lancer le test
        fenetre.add(new JLabel(
                "Fermez la fenetre pour tester la sauvegarde.",
                JLabel.CENTER));

        // Sauvegarde lors de la fermeture
        fenetre.addWindowListener(
                new java.awt.event.WindowAdapter() {

            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {

                try {

                    sauvegarde.sauvegarder(profils, scores);

                    System.out.println(
                            "Fermeture de la fenetre...");

                    // AJOUT : recharger les données sauvegardées
                    SauvegardeJSON.Donnees donnees =
                            sauvegarde.charger();

                    // AJOUT : vérifier les profils
                    verifier(
                            donnees.getProfils().size() == 1,
                            "Profil sauvegarde a la fermeture");

                    // AJOUT : vérifier les scores
                    verifier(
                            donnees.getScores().size() == 1,
                            "Score sauvegarde a la fermeture");

                    // AJOUT : vérifier le mot de passe
                    verifier(
                            donnees.getProfils().get(0)
                                    .verifierMotDePasse(
                                            "1234".toCharArray()),
                            "Mot de passe conserve");

                    // AJOUT : vérifier la valeur du score
                    verifier(
                            donnees.getScores().get(0)
                                    .getBonnesReponses() == 8,
                            "Score conserve correctement");

                    System.out.println(
                            "\nTEST DE FERMETURE REUSSI !");

                } finally {

                    // Fermer la fenêtre
                    fenetre.dispose();

                    // AJOUT : supprimer le fichier temporaire
                    try {

                        Files.deleteIfExists(fichierTest);

                    } catch (IOException ex) {

                        System.err.println(
                                "Impossible de supprimer le fichier test.");
                    }
                }
            }
        });

        fenetre.setLocationRelativeTo(null);
        fenetre.setVisible(true);
    }

    // AJOUT : méthode de vérification
    private static void verifier(
            boolean condition, String description) {

        if (!condition) {

            throw new AssertionError("[ECHEC] " + description);
        }

        System.out.println("[OK] " + description);
    }
}