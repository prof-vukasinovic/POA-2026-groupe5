package application;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.util.List;
import java.util.function.Consumer;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;

import model.Niveau;
import scores.GestionScores;

// Classe permettant de sélectionner un niveau
// selon la progression de l'utilisateur
public class PanelNiveaux extends JPanel {

    private static final long serialVersionUID = 1L;

    public PanelNiveaux(
            List<Niveau> niveaux,
            GestionScores scores,
            int idProfil,
            Consumer<Niveau> commencer,
            Runnable retour) {

        setLayout(new BorderLayout(15, 15));

        setBorder(BorderFactory.createEmptyBorder(
                25, 45, 25, 45));

        // Titre de la page
        JLabel titre = new JLabel(
                "Choisir un niveau - Réussite à "
                + (int) GestionScores.SEUIL_REUSSITE
                + " %",
                JLabel.CENTER
        );

        add(titre, BorderLayout.NORTH);

        // Panneau contenant la liste des niveaux
        JPanel liste = new JPanel(
                new GridLayout(0, 1, 10, 10));

        // Récupération des identifiants des niveaux
        List<Integer> ids = niveaux.stream()
                .map(Niveau::getId)
                .toList();

        for (Niveau niveau : niveaux) {

            // Vérifier si le niveau est accessible
            boolean accessible = scores.niveauAccessible(
                    idProfil,
                    niveau.getId(),
                    ids
            );

            // Récupérer le meilleur résultat obtenu
            double meilleur =
                    scores.getMeilleurPourcentageQCM(
                            idProfil,
                            niveau.getId()
                    );

            JPanel ligne = new JPanel(
                    new BorderLayout(10, 5));

            ligne.setBorder(
                    BorderFactory.createTitledBorder(
                            niveau.toString()));

            String statut;

            // Déterminer le statut du niveau
            if (scores.niveauReussi(
                    idProfil, niveau.getId())) {

                statut = "Réussi";

            } else if (accessible) {

                statut = "Disponible";

            } else {

                statut = "Verrouillé";
            }

            JLabel information = new JLabel(
                    statut
                    + " - Meilleur résultat : "
                    + String.format("%.1f %%", meilleur)
            );

            ligne.add(information, BorderLayout.CENTER);

            // Bouton de lancement du niveau
            JButton bouton = new JButton(
                    accessible ? "Commencer" : "Verrouillé"
            );

            // Désactiver les niveaux verrouillés
            bouton.setEnabled(accessible);

            bouton.addActionListener(
                    e -> commencer.accept(niveau));

            ligne.add(bouton, BorderLayout.EAST);

            liste.add(ligne);
        }

        add(new JScrollPane(liste), BorderLayout.CENTER);

        // Bouton de retour à l'accueil
        JButton accueil =
                new JButton("Retour à l'accueil");

        accueil.addActionListener(e -> retour.run());

        JPanel bas = new JPanel();

        bas.add(accueil);

        add(bas, BorderLayout.SOUTH);
    }
}