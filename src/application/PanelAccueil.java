package application;

import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridBagLayout;
import java.awt.GridLayout;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

import utilisateurs.ProfilUtilisateur;

public class PanelAccueil extends JPanel {

    private GestionApplication application;

    public PanelAccueil(GestionApplication application) {

        this.application = application;

        setLayout(new BorderLayout(20, 20));

        setBorder(BorderFactory.createEmptyBorder(
                50, 80, 50, 80));

        // Titre
        JLabel titre = new JLabel(
                "Bienvenue dans l'application Java",
                SwingConstants.CENTER);

        titre.setFont(new Font("Arial", Font.BOLD, 25));

        add(titre, BorderLayout.NORTH);

        // Centrer les boutons
        JPanel centre = new JPanel(new GridBagLayout());

        JPanel boutons = new JPanel(
                new GridLayout(4, 1, 15, 15));

        // Création des boutons
        JButton resultats = new JButton("Voir mes résultats");

        JButton deconnexion = new JButton("Se déconnecter");

        JButton supprimer = new JButton("Supprimer mon profil");

        JButton quitter = new JButton("Quitter");

        boutons.add(resultats);
        boutons.add(deconnexion);
        boutons.add(supprimer);
        boutons.add(quitter);

        centre.add(boutons);

        add(centre, BorderLayout.CENTER);

        // Voir les résultats
        resultats.addActionListener(e ->

                application.getFenetre()
                        .afficherEcran("resultats")
        );

        // Déconnexion
        deconnexion.addActionListener(e -> {

            application.getGestionProfils()
                    .deconnecterProfil();

            application.getFenetre()
                    .afficherEcran("connexion");
        });

        // Suppression du profil
        supprimer.addActionListener(e -> supprimerProfil());

        // Quitter l'application
        quitter.addActionListener(e -> {

            application.sauvegarderDonnees();

            System.exit(0);
        });
    }

    // Supprimer le profil actuellement connecté
    private void supprimerProfil() {

        ProfilUtilisateur profil =
                application.getGestionProfils()
                        .getProfilActuel();

        if (profil == null) {

            JOptionPane.showMessageDialog(
                    this,
                    "Aucun profil connecté.",
                    "Erreur",
                    JOptionPane.ERROR_MESSAGE
            );

            return;
        }

        // Demander une confirmation
        int confirmation = JOptionPane.showOptionDialog(
                this,
                "Voulez-vous vraiment supprimer le profil "
                        + profil.getPseudo()
                        + " ?\n\n"
                        + "Tous vos résultats seront supprimés.\n"
                        + "Cette action est irréversible.",
                "Suppression du compte",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE,
                null,
                new String[] {"Supprimer", "Annuler"},
                "Annuler"
        );

        if (confirmation == JOptionPane.YES_OPTION) {

            int idProfil = profil.getId();

            // Supprimer le profil
            boolean suppressionReussie =
                    application.getGestionProfils()
                            .supprimerProfil(idProfil);

            if (!suppressionReussie) {

                JOptionPane.showMessageDialog(
                        this,
                        "Impossible de supprimer le profil.",
                        "Erreur",
                        JOptionPane.ERROR_MESSAGE
                );

                return;
            }

            // Supprimer les scores associés
            application.getGestionScores()
                    .supprimerScoresProfil(idProfil);

            // Déconnexion
            application.getGestionProfils()
                    .deconnecterProfil();

            // Mettre à jour le JSON
            application.sauvegarderDonnees();

            JOptionPane.showMessageDialog(
                    this,
                    "Profil supprimé avec succès !"
            );

            // Retour à la connexion
            application.getFenetre()
                    .afficherEcran("connexion");
        }
    }
}