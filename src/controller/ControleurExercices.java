package controller;

import java.util.List;

import model.ExerciceCode;
import model.ResultatExercice;
import model.VerificateurReponse;
import view.PanelExercice;

public class ControleurExercices {

    private final List<ExerciceCode> exercices;
    private final PanelExercice vue;
    private final EcouteurResultat ecouteur;
    private int position = 0;

    public ControleurExercices(List<ExerciceCode> exercices, PanelExercice vue, EcouteurResultat ecouteur) {
        this.exercices = exercices;
        this.vue = vue;
        this.ecouteur = ecouteur;

        vue.ajouterEcouteurIndice(e -> afficherIndice());
        vue.ajouterEcouteurValider(e -> validerReponse());
        vue.ajouterEcouteurSuivant(e -> exerciceSuivant());

        if (exercices.isEmpty()) {
            vue.afficherMessage("Aucun exercice disponible.");
        } else {
            afficherExercice();
        }
    }

    private void afficherExercice() {
        ExerciceCode exercice = exercices.get(position);
        String titre = "Niveau " + exercice.getNiveau() + " - Exercice "
                + (position + 1) + "/" + exercices.size();
        vue.afficherExercice(titre, exercice.getEnonce(), exercice.getCode());
    }

    private void afficherIndice() {
        vue.afficherMessage("Indice : " + exercices.get(position).getIndice());
    }

    private void validerReponse() {
        List<String> reponses = vue.getReponses();
        if (VerificateurReponse.contientVide(reponses)) {
            vue.afficherMessage("Il faut répondre avant de valider.");
            return;
        }

        ExerciceCode exercice = exercices.get(position);
        ResultatExercice resultat = VerificateurReponse.verifier(exercice, reponses);

        String message = resultat.isReussi() ? "Bonne réponse !" : "Mauvaise réponse.";
        message += "\nSolution :\n" + String.join("\n", exercice.getReponsesAttendues());
        message += "\nExplication : " + exercice.getExplication();

        boolean resteDesExercices = position < exercices.size() - 1;
        if (!resteDesExercices) {
            message += "\nSérie terminée !";
        }
        vue.afficherCorrection(message, resteDesExercices);
        ecouteur.resultatObtenu(resultat);
    }

    private void exerciceSuivant() {
        position++;
        afficherExercice();
    }
}