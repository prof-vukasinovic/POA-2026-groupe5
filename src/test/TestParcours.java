package test;

import java.io.IOException;
import java.util.List;

import javax.swing.SwingUtilities;

import model.BanqueExercices;
import model.ExerciceCode;

public class TestParcours {

    public static void main(String[] args) {
        try {
            List<ExerciceCode> trous = BanqueExercices.chargerTrous(BanqueExercices.FICHIER_TROUS);
            List<ExerciceCode> corrections = BanqueExercices.chargerCorrections(BanqueExercices.FICHIER_CORRECTIONS);
            System.out.println("Exercices chargés : " + (trous.size() + corrections.size()));

            SwingUtilities.invokeLater(() -> TestEcrans.ouvrir(trous, corrections));
        } catch (IOException e) {
            System.out.println(e.getMessage());
        }
    }
}
