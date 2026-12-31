package model;

import java.util.List;

public class VerificateurReponse {

    public static boolean contientVide(List<String> reponses) {
        for (String reponse : reponses) {
            if (reponse.isBlank()) {
                return true;
            }
        }
        return false;
    }

    public static ResultatExercice verifier(ExerciceCode exercice, List<String> reponses) {
        List<String> attendues = exercice.getReponsesAttendues();
        boolean reussi = reponses.size() == attendues.size();

        for (int i = 0; i < attendues.size() && reussi; i++) {
            reussi = estCorrecte(reponses.get(i), attendues.get(i));
        }
        return new ResultatExercice(exercice.getId(), exercice.getNiveau(), reussi);
    }

    private static boolean estCorrecte(String saisie, String attendue) {
        return nettoyer(saisie).equals(nettoyer(attendue));
    }

    private static String nettoyer(String texte) {
        String resultat = texte.trim();
        resultat = resultat.replaceAll("\\s+", " ");
        resultat = resultat.replaceAll(" ?([-+*/%=<>!&|.,;(){}\\[\\]]) ?", "$1");
        return resultat;
    }
}
