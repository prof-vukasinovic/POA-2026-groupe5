package application;

import java.awt.CardLayout;

import javax.swing.JFrame;
import javax.swing.JPanel;

public class FenetrePrincipale extends JFrame {

    private CardLayout cartes;
    private JPanel conteneur;

    private GestionApplication application;

    private PanelResultats panelResultats;

    public FenetrePrincipale() {

        setTitle("Apprendre le Java");
        setSize(900, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Initialisation de l'application
        application = new GestionApplication();
        application.setFenetre(this);

        // Gestion des différents écrans
        cartes = new CardLayout();
        conteneur = new JPanel(cartes);

        // Écran de connexion et d'inscription
        conteneur.add(
                new PanelProfils(application),
                "connexion");

        // Menu principal
        conteneur.add(
                new PanelAccueil(application),
                "accueil");

        // Écran des résultats
        panelResultats = new PanelResultats(application);

        conteneur.add(panelResultats, "resultats");

        add(conteneur);

        // Affichage de la connexion au démarrage
        afficherEcran("connexion");

        setVisible(true);
    }

    public void afficherEcran(String nom) {

        // Interdire l'accès au menu sans connexion
        if (!nom.equals("connexion")
                && application.getGestionProfils()
                        .getProfilActuel() == null) {

            cartes.show(conteneur, "connexion");

            return;
        }

        if (nom.equals("resultats")) {

            panelResultats.afficherResultats();
        }

        cartes.show(conteneur, nom);
    }
}