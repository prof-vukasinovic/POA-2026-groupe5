package application;

import java.awt.CardLayout;

import javax.swing.JFrame;
import javax.swing.JPanel;

// AJOUT : imports nécessaires à l'intégration du QCM
import java.awt.BorderLayout;
import java.io.IOException;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JOptionPane;

import controller.ControleurQCM;
import model.BanqueQCM;
import model.QCM;
import scores.Score;
import utilisateurs.ProfilUtilisateur;
import view.PanelQCM;

public class FenetrePrincipale extends JFrame {

    private CardLayout cartes;
    private JPanel conteneur;

    private GestionApplication application;

    private PanelResultats panelResultats;

    // AJOUT : écran contenant le QCM et ses boutons
    private JPanel ecranQCM;

    public FenetrePrincipale() {

        setTitle("Apprendre le Java");
        setSize(900, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Initialisation de l'application
        application = new GestionApplication();

        application.setFenetre(this);

        // Création du conteneur principal
        cartes = new CardLayout();

        conteneur = new JPanel(cartes);

        // Interface de connexion
        conteneur.add(
                new PanelProfils(application),
                "connexion");

        // Interface d'accueil
        conteneur.add(
                new PanelAccueil(application),
                "accueil");

        // Interface des résultats
        panelResultats = new PanelResultats(application);

        conteneur.add(
                panelResultats,
                "resultats");

        add(conteneur);

        // Affichage de la connexion au démarrage
        afficherEcran("connexion");

        setVisible(true);
    }

    public void afficherEcran(String nom) {

        // Vérifier qu'un utilisateur est connecté
        if (!nom.equals("connexion")
                && application.getGestionProfils()
                        .getProfilActuel() == null) {

            cartes.show(conteneur, "connexion");

            return;
        }

        // Actualiser automatiquement les résultats
        if (nom.equals("resultats")) {

            panelResultats.afficherResultats();
        }

        cartes.show(conteneur, nom);
    }

    // AJOUT : méthode permettant de démarrer un nouveau QCM
    public void demarrerQCM() {

        // Récupérer l'utilisateur actuellement connecté
        ProfilUtilisateur profil =
                application.getGestionProfils()
                        .getProfilActuel();

        if (profil == null) {

            afficherEcran("connexion");

            return;
        }

        try {

            // Charger les questions depuis data/qcm.json
            List<QCM> questions =
                    BanqueQCM.chargerQuestions();

            // Vérifier que des questions sont disponibles
            if (questions.isEmpty()) {

                JOptionPane.showMessageDialog(
                        this,
                        "Aucune question disponible.");

                return;
            }

            // Supprimer l'ancien écran QCM s'il existe
            if (ecranQCM != null) {

                conteneur.remove(ecranQCM);
            }

            // Créer un nouvel écran QCM
            ecranQCM = new JPanel(new BorderLayout());

            // Réutiliser l'interface développée par Ziyad
            PanelQCM panelQCM = new PanelQCM();

            // Créer les boutons de navigation
            JButton retour =
                    new JButton("Retour à l'accueil");

            JButton resultats =
                    new JButton("Voir mes résultats");

            // Désactiver les résultats avant la fin du QCM
            resultats.setEnabled(false);

            JPanel boutons = new JPanel();

            boutons.add(retour);
            boutons.add(resultats);

            ecranQCM.add(
                    panelQCM,
                    BorderLayout.CENTER);

            ecranQCM.add(
                    boutons,
                    BorderLayout.SOUTH);

            // Initialiser le contrôleur du QCM
            // L'action suivante est exécutée à la fin du QCM
            new ControleurQCM(
                    questions,
                    panelQCM,
                    (bonnesReponses, nombreQuestions) -> {

                        // Créer un score associé à l'utilisateur
                        Score score = new Score(
                                profil.getId(),
                                bonnesReponses,
                                nombreQuestions);

                        // Ajouter le score aux résultats
                        application.getGestionScores()
                                .ajouterScore(score);

                        // Sauvegarder les données dans le JSON
                        application.sauvegarderDonnees();

                        // Autoriser l'accès aux résultats
                        resultats.setEnabled(true);
                    });

            // Action du bouton retour
            retour.addActionListener(e -> {

                // Confirmer l'abandon si le QCM est en cours
                if (!resultats.isEnabled()) {

                    int confirmation =
                            JOptionPane.showConfirmDialog(
                                    this,
                                    "Le QCM n'est pas terminé.\n"
                                    + "Voulez-vous vraiment quitter ?",
                                    "Abandon du QCM",
                                    JOptionPane.YES_NO_OPTION
                            );

                    if (confirmation != JOptionPane.YES_OPTION) {

                        return;
                    }
                }

                afficherEcran("accueil");
            });

            // Action du bouton résultats
            resultats.addActionListener(e ->

                    afficherEcran("resultats")
            );

            // Ajouter l'écran QCM au CardLayout
            conteneur.add(ecranQCM, "qcm");

            // Afficher le QCM
            afficherEcran("qcm");

        } catch (IOException e) {

            // Gérer les erreurs de chargement du JSON
            JOptionPane.showMessageDialog(
                    this,
                    "Impossible de charger les QCM :\n"
                    + e.getMessage(),
                    "Erreur",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }
}