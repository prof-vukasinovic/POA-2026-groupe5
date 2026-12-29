package test;

import java.util.List;

import model.ExerciceATrous;
import model.ExerciceCode;
import model.ExerciceCorrection;
import model.VerificateurReponse;

public class TestVerification {

    public static void main(String[] args) {
        ExerciceCode trous = new ExerciceATrous("trou-test", "Complète.", 2,
                "___ nom = ___;", List.of("String", "\"Ali\""), "", "");
        ExerciceCode correction = new ExerciceCorrection("corr-test", "Corrige.", 2,
                "int x = 5", "int x = 5;", "", "");

        tester("trous corrects", trous, List.of(" String ", "\"Ali\""), true);
        tester("mauvaise majuscule", trous, List.of("string", "\"Ali\""), false);
        tester("trou vide", trous, List.of("String", ""), false);
        tester("correction juste", correction, List.of("int x=5 ;"), true);
        tester("correction fausse", correction, List.of("int x = 5"), false);
        tester("correction vide", correction, List.of("  "), false);
    }

    private static void tester(String nom, ExerciceCode exercice, List<String> reponses, boolean attendu) {
        boolean obtenu = VerificateurReponse.verifier(exercice, reponses).isReussi();
        System.out.println((obtenu == attendu ? "OK     : " : "ERREUR : ") + nom);
    }
}
