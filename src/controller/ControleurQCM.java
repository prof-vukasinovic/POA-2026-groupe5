package controller;

import java.util.List;

import model.QCM;
import view.PanelQCM;

public class ControleurQCM {

    private final List<QCM> questions;
    private final PanelQCM vue;
    private int indiceQuestion = 0;

    public ControleurQCM(List<QCM> questions, PanelQCM vue) {
        this.questions = List.copyOf(questions);
        this.vue = vue;

        vue.ajouterEcouteurValider(e -> validerReponse());
        vue.ajouterEcouteurSuivant(e -> questionSuivante());

        if (this.questions.isEmpty()) {
            vue.afficherMessage("Aucune question disponible.");
        } else {
            afficherQuestion();
        }
    }

    private void afficherQuestion() {
        QCM question = questions.get(indiceQuestion);
        String titre = "Niveau " + question.getNiveau() + " - Question "
                + (indiceQuestion + 1) + "/" + questions.size();
        vue.afficherQuestion(titre, question.getEnonce(), question.getChoix());
    }

    private void validerReponse() {
        int selection = vue.getIndiceSelectionne();
        if (selection == -1) {
            vue.afficherMessage("Sélectionnez une réponse avant de valider.");
            return;
        }

        QCM question = questions.get(indiceQuestion);
        String message = question.verifierReponse(selection)
                ? "Bonne réponse !"
                : "Mauvaise réponse.\nBonne réponse : " + question.getBonneReponse();
        message += "\n" + question.getExplication();

        boolean resteDesQuestions = indiceQuestion < questions.size() - 1;
        if (!resteDesQuestions) {
            message += "\n\nQCM terminé !";
        }
        vue.afficherCorrection(message, resteDesQuestions);
    }

    private void questionSuivante() {
        if (indiceQuestion < questions.size() - 1) {
            indiceQuestion++;
            afficherQuestion();
        }
    }
}
