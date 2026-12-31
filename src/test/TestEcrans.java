package test;

import java.util.List;

import javax.swing.JFrame;
import javax.swing.JTabbedPane;
import javax.swing.SwingUtilities;

import controller.ControleurExercices;
import controller.EcouteurResultat;
import model.ExerciceATrous;
import model.ExerciceCode;
import model.ExerciceCorrection;
import view.PanelATrous;
import view.PanelCorrection;

public class TestEcrans {

    public static void main(String[] args) {
        List<ExerciceCode> trous = List.of(new ExerciceATrous("trou-test", "Complète le type.", 2,
                "___ age = 20;", List.of("int"),
                "C'est le type des entiers.", "int stocke un entier."));

        List<ExerciceCode> corrections = List.of(new ExerciceCorrection("corr-test", "Corrige l'erreur.", 2,
                "int x = 5", "int x = 5;",
                "Regarde la fin de la ligne.", "Une instruction se termine par ;"));

        SwingUtilities.invokeLater(() -> ouvrir(trous, corrections));
    }

    static void ouvrir(List<ExerciceCode> trous, List<ExerciceCode> corrections) {
        EcouteurResultat ecouteur = r ->
                System.out.println(r.getIdExercice() + " réussi : " + r.isReussi());

        PanelATrous vueTrous = new PanelATrous();
        PanelCorrection vueCorrection = new PanelCorrection();
        new ControleurExercices(trous, vueTrous, ecouteur);
        new ControleurExercices(corrections, vueCorrection, ecouteur);

        JTabbedPane onglets = new JTabbedPane();
        onglets.addTab("Exercices à trous", vueTrous);
        onglets.addTab("Correction de code", vueCorrection);

        JFrame fenetre = new JFrame("Exercices");
        fenetre.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        fenetre.setContentPane(onglets);
        fenetre.setSize(700, 550);
        fenetre.setLocationRelativeTo(null);
        fenetre.setVisible(true);
    }
}
