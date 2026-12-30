package application;

import java.awt.BorderLayout;
import java.awt.GridLayout;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;

import utilisateurs.ProfilUtilisateur;

public class PanelResultats extends JPanel {

    private GestionApplication application;

    private JLabel pseudo;
    private JLabel nombreQCM;
    private JLabel bonnesReponses;
    private JLabel moyenne;

    public PanelResultats(GestionApplication application) {

        this.application = application;

        setLayout(new BorderLayout(15, 15));
        setBorder(BorderFactory.createEmptyBorder(30, 50, 30, 50));

        JLabel titre = new JLabel("Mes résultats", JLabel.CENTER);
        add(titre, BorderLayout.NORTH);

        JPanel informations = new JPanel(new GridLayout(4, 1, 10, 10));

        pseudo = new JLabel();
        nombreQCM = new JLabel();
        bonnesReponses = new JLabel();
        moyenne = new JLabel();

        informations.add(pseudo);
        informations.add(nombreQCM);
        informations.add(bonnesReponses);
        informations.add(moyenne);

        add(informations, BorderLayout.CENTER);

        JButton actualiser = new JButton("Actualiser");
        JButton retour = new JButton("Retour à l'accueil");

        JPanel boutons = new JPanel();

        boutons.add(actualiser);
        boutons.add(retour);

        add(boutons, BorderLayout.SOUTH);

        actualiser.addActionListener(e -> afficherResultats());

        retour.addActionListener(e ->
                application.getFenetre().afficherEcran("accueil"));

        afficherResultats();
    }

    public void afficherResultats() {

        ProfilUtilisateur profil =
                application.getGestionProfils().getProfilActuel();

        if (profil == null) {

            pseudo.setText("Aucun profil sélectionné.");
            nombreQCM.setText("");
            bonnesReponses.setText("");
            moyenne.setText("");

            return;
        }

        int id = profil.getId();

        pseudo.setText("Profil : " + profil.getPseudo());

        nombreQCM.setText("QCM effectués : "
                + application.getGestionScores().getNombreQCM(id));

        bonnesReponses.setText("Bonnes réponses : "
                + application.getGestionScores()
                        .getTotalBonnesReponses(id));

        moyenne.setText("Moyenne : "
                + String.format("%.2f",
                        application.getGestionScores().getMoyenne(id))
                + " %");
    }
}