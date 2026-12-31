package test;

import java.io.IOException;
import java.nio.file.Path;

import model.BanqueExercices;

public class TestChargement {

    public static void main(String[] args) {
        try {
            System.out.println("Trous : " + BanqueExercices.chargerTrous(BanqueExercices.FICHIER_TROUS).size());
            System.out.println("Corrections : "
                    + BanqueExercices.chargerCorrections(BanqueExercices.FICHIER_CORRECTIONS).size());

            BanqueExercices.chargerTrous(Path.of("data", "inconnu.json"));
        } catch (IOException e) {
            System.out.println(e.getMessage());
        }
    }
}
