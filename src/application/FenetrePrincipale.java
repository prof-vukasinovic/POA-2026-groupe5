package application;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

import java.io.IOException;
import java.util.Comparator;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;

import controller.ControleurQCM;
import model.BanqueQCM;
import model.Niveau;
import model.QCM;
import scores.GestionScores;
import scores.Score;
import utilisateurs.ProfilUtilisateur;
import view.PanelQCM;

public class FenetrePrincipale extends JFrame {

    private static final long serialVersionUID = 1L;

    private final CardLayout cartes = new CardLayout();

    private final JPanel conteneur = new JPanel(cartes);

    private final GestionApplication application;

    private final PanelResultats panelResultats;

    // AJOUT : écran de classement
    private final PanelClassement panelClassement;

    // AJOUT : écran de sélection des niveaux
    private JPanel panelNiveaux;

    // AJOUT : écran du QCM en cours
    private JPanel panelSession;

    // AJOUT : afficher les points du classement
    private final JLabel pointsClassement =
            new JLabel("", JLabel.CENTER);

    public FenetrePrincipale() {

        super("Apprendre le Java");

        setSize(900, 600);

        setLocationRelativeTo(null);

        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);

        application = new GestionApplication();

        application.setFenetre(this);

        // Sauvegarde automatique lors de la fermeture
        addWindowListener(new WindowAdapter() {

            @Override
            public void windowClosing(WindowEvent e) {

                application.sauvegarderDonnees();

                dispose();
            }
        });

        // Écran de connexion et d'inscription
        conteneur.add(
                new PanelProfils(application),
                "connexion"
        );

        // MODIFICATION : conserver le menu d'accueil
        // et lui ajouter un bouton Classement
        JPanel accueil = new JPanel(new BorderLayout());

        accueil.add(
                new PanelAccueil(application),
                BorderLayout.CENTER
        );

        // AJOUT : bouton Classement
        JButton boutonClassement =
                new JButton("Classement");

        boutonClassement.addActionListener(
                e -> afficherEcran("classement"));

        JPanel basAccueil = new JPanel();

        basAccueil.add(boutonClassement);

        accueil.add(basAccueil, BorderLayout.SOUTH);

        conteneur.add(accueil, "accueil");

        // Écran des résultats
        panelResultats = new PanelResultats(application);

        JPanel resultats = new JPanel(new BorderLayout());

        resultats.add(
                panelResultats,
                BorderLayout.CENTER
        );

        // AJOUT : afficher les points non cumulables
        // séparément des résultats historiques
        resultats.add(
                pointsClassement,
                BorderLayout.NORTH
        );

        conteneur.add(resultats, "resultats");

        // AJOUT : création de l'écran du classement
        panelClassement = new PanelClassement(application);

        conteneur.add(
                panelClassement,
                "classement"
        );

        add(conteneur);

        afficherEcran("connexion");

        setVisible(true);
    }

    public void afficherEcran(String nom) {

        // Actualiser les résultats du profil connecté
        if ("resultats".equals(nom)) {

            panelResultats.afficherResultats();

            ProfilUtilisateur profil =
                    application.getGestionProfils()
                            .getProfilActuel();

            // AJOUT : actualiser les points de classement
            if (profil != null) {

                int points =
                        application.getGestionScores()
                                .getPointsClassement(
                                        profil.getId());

                pointsClassement.setText(
                        "Points de classement : "
                        + points
                        + " (meilleur score par activité)"
                );

            } else {

                pointsClassement.setText("");
            }
        }

        // AJOUT : actualiser le classement
        // avant de l'afficher
        if ("classement".equals(nom)) {

            panelClassement.actualiser();
        }

        cartes.show(conteneur, nom);
    }


    // ===================================================
    // MODIFICATION : SÉLECTION DU NIVEAU
    // ===================================================

    public void demarrerQCM() {

        ProfilUtilisateur profil =
                application.getGestionProfils()
                        .getProfilActuel();

        // Vérifier qu'un utilisateur est connecté
        if (profil == null) {

            afficherEcran("connexion");

            return;
        }

        try {

            // Charger les niveaux depuis le fichier JSON
            List<Niveau> niveaux =
                    BanqueQCM.chargerNiveaux()
                            .stream()
                            .filter(niveau ->
                                    !niveau.getExercices(
                                            QCM.class).isEmpty())
                            .sorted(Comparator.comparingInt(
                                    Niveau::getId))
                            .toList();

            if (niveaux.isEmpty()) {

                JOptionPane.showMessageDialog(
                        this,
                        "Aucun niveau QCM disponible."
                );

                return;
            }

            // Supprimer l'ancien écran des niveaux
            if (panelNiveaux != null) {

                conteneur.remove(panelNiveaux);
            }

            // AJOUT : création d'un écran de sélection
            // adapté à la progression du profil connecté
            panelNiveaux = new PanelNiveaux(
                    niveaux,
                    application.getGestionScores(),
                    profil.getId(),

                    niveau -> demarrerQCM(niveau, niveaux),

                    () -> afficherEcran("accueil")
            );

            conteneur.add(panelNiveaux, "niveaux");

            afficherEcran("niveaux");

            conteneur.revalidate();

            conteneur.repaint();

        } catch (IOException e) {

            JOptionPane.showMessageDialog(
                    this,
                    e.getMessage(),
                    "Erreur de chargement des niveaux",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }


    // ===================================================
    // AJOUT : LANCEMENT DU QCM D'UN NIVEAU
    // ===================================================

    private void demarrerQCM(
            Niveau niveau,
            List<Niveau> niveaux) {

        ProfilUtilisateur profil =
                application.getGestionProfils()
                        .getProfilActuel();

        if (profil == null) {

            afficherEcran("connexion");

            return;
        }

        int idProfil = profil.getId();

        GestionScores scores =
                application.getGestionScores();

        List<Integer> ids = niveaux.stream()
                .map(Niveau::getId)
                .toList();

        // Vérification supplémentaire de l'accessibilité
        // du niveau avant de lancer un QCM
        if (!scores.niveauAccessible(
                idProfil,
                niveau.getId(),
                ids)) {

            JOptionPane.showMessageDialog(
                    this,
                    "Ce niveau est verrouillé."
            );

            return;
        }

        // Récupérer uniquement les QCM du niveau choisi
        List<QCM> questions =
                niveau.getExercices(QCM.class);

        if (questions.isEmpty()) {
            return;
        }

        PanelQCM vue = new PanelQCM();

        JButton retour =
                new JButton("Choisir un niveau");

        JButton resultats =
                new JButton("Voir mes résultats");

        resultats.setEnabled(false);

        // Création du contrôleur du QCM
        ControleurQCM controleur = new ControleurQCM(

                questions,

                vue,

                (bonnes, total) -> {

                    // AJOUT : enregistrer le score avec
                    // l'identifiant du niveau
                    Score score = new Score(

                            idProfil,
                            bonnes,
                            total,
                            niveau.getId(),
                            GestionScores.TYPE_QCM,

                            "niveau-" + niveau.getId()
                    );

                    // Enregistrement du résultat
                    scores.ajouterScore(score);

                    // Sauvegarde dans le fichier JSON
                    application.sauvegarderDonnees();

                    resultats.setEnabled(true);

                    // AJOUT : informer l'utilisateur
                    // lorsqu'un niveau est réussi
                    if (scores.niveauReussi(
                            idProfil,
                            niveau.getId())) {

                        JOptionPane.showMessageDialog(
                                this,
                                "Niveau réussi ! "
                                + "Le niveau suivant est "
                                + "disponible s'il existe."
                        );
                    }
                }
        );

        // Bouton permettant de revenir aux niveaux
        retour.addActionListener(e -> {

            // AJOUT : demander confirmation
            // si le QCM n'est pas terminé
            if (!controleur.estTermine()) {

                int confirmation =
                        JOptionPane.showConfirmDialog(
                                this,
                                "Abandonner ce QCM ? "
                                + "Le résultat ne sera pas "
                                + "enregistré.",
                                "Abandon",
                                JOptionPane.YES_NO_OPTION
                        );

                if (confirmation != JOptionPane.YES_OPTION) {
                    return;
                }
            }

            demarrerQCM();
        });

        // Afficher les résultats
        resultats.addActionListener(
                e -> afficherEcran("resultats"));

        // Suppression de l'ancienne session
        if (panelSession != null) {

            conteneur.remove(panelSession);
        }

        // Création du panneau du QCM
        panelSession = new JPanel(new BorderLayout());

        panelSession.add(vue, BorderLayout.CENTER);

        JPanel boutons = new JPanel();

        boutons.add(retour);

        boutons.add(resultats);

        panelSession.add(
                boutons,
                BorderLayout.SOUTH
        );

        conteneur.add(panelSession, "qcm");

        afficherEcran("qcm");

        conteneur.revalidate();

        conteneur.repaint();
    }
}