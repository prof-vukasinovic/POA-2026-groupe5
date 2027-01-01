package application;

import java.awt.BorderLayout;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

import scores.GestionScores.EntreeClassement;

// Classe représentant l'interface graphique du classement
public class PanelClassement extends JPanel {

    private static final long serialVersionUID = 1L;

    private final GestionApplication application;

    // Modèle du tableau de classement
    private final DefaultTableModel modele =
            new DefaultTableModel(
                    new Object[] {
                            "Rang",
                            "Pseudonyme",
                            "Points"
                    },
                    0
            ) {

                // Empêcher de modifier directement les valeurs
                @Override
                public boolean isCellEditable(
                        int ligne,
                        int colonne) {

                    return false;
                }
            };

    public PanelClassement(GestionApplication application) {

        this.application = application;

        setLayout(new BorderLayout(15, 15));

        setBorder(BorderFactory.createEmptyBorder(
                25, 45, 25, 45));

        // Titre du classement
        JLabel titre = new JLabel(
                "Classement des utilisateurs",
                JLabel.CENTER
        );

        add(titre, BorderLayout.NORTH);

        // Création du tableau
        JTable table = new JTable(modele);

        table.setFillsViewportHeight(true);

        add(new JScrollPane(table), BorderLayout.CENTER);

        // Bouton de retour
        JButton retour =
                new JButton("Retour à l'accueil");

        retour.addActionListener(e ->
                application.getFenetre()
                        .afficherEcran("accueil"));

        JPanel bas = new JPanel();

        bas.add(retour);

        add(bas, BorderLayout.SOUTH);
    }

    // Actualiser le classement lors de son ouverture
    public void actualiser() {

        // Supprimer les anciennes lignes du tableau
        modele.setRowCount(0);

        // Récupérer le classement calculé par GestionScores
        for (EntreeClassement ligne :
                application.getGestionScores()
                        .getClassement(
                                application.getGestionProfils()
                                        .getProfils())) {

            modele.addRow(new Object[] {

                    ligne.rang(),
                    ligne.pseudo(),
                    ligne.points()
            });
        }
    }
}