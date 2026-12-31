package test;

import java.util.List;

import model.ExerciceATrous;
import model.ExerciceCode;
import model.ExerciceCorrection;

public class TestExercices {

    public static void main(String[] args) {
        ExerciceCode trous = new ExerciceATrous("trou-test", "Complète le type.", 2,
                "___ age = 20;", List.of("int"),
                "C'est le type des entiers.", "int stocke un entier.");

        ExerciceCode correction = new ExerciceCorrection("corr-test", "Corrige l'erreur.", 2,
                "int x = 5", "int x = 5;",
                "Regarde la fin de la ligne.", "Une instruction se termine par ;");

        System.out.println(trous.getEnonce() + " -> " + trous.getReponsesAttendues());
        System.out.println(correction.getEnonce() + " -> " + correction.getReponsesAttendues());
    }
}