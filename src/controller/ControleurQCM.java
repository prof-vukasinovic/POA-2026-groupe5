package controller;

import java.util.List;
import java.util.function.BiConsumer;

import model.QCM;
import view.PanelQCM;

public class ControleurQCM {

    private final List<QCM> questions;
    private final PanelQCM vue;
    private int indiceQuestion = 0;

    // AJOUT : mémoriser le nombre de bonnes réponses
    private int bonnesReponses = 0;

    // AJOUT : empêcher de valider plusieurs fois
    // une même question
    private boolean questionValidee = false;

    // AJOUT : déterminer si le QCM est terminé
    private boolean termine = false;

    // AJOUT : transmettre le résultat final à l'application
    private final BiConsumer<Integer, Integer> finQCM;

    // MODIFICATION : constructeur conservé pour
    // la compatibilité avec les anciens tests
    public ControleurQCM(List<QCM> questions, PanelQCM vue) {

        this(questions, vue, (bonnes, total) -> {});
    }

    // AJOUT : constructeur permettant de récupérer le score
    public ControleurQCM(
            List<QCM> questions,
            PanelQCM vue,
            BiConsumer<Integer, Integer> finQCM) {

        this.questions = List.copyOf(questions);
        this.vue = vue;
        this.finQCM = finQCM;

        vue.ajouterEcouteurValider(
                e -> validerReponse());

        vue.ajouterEcouteurSuivant(
                e -> questionSuivante());

        if (this.questions.isEmpty()) {

            vue.afficherMessage(
                    "Aucune question disponible.");

        } else {

            afficherQuestion();
        }
    }

    private void afficherQuestion() {

        // AJOUT : autoriser la validation de la nouvelle question
        questionValidee = false;

        QCM question = questions.get(indiceQuestion);

        String titre = "Niveau " + question.getNiveau()
                + " - Question "
                + (indiceQuestion + 1)
                + "/" + questions.size();

        vue.afficherQuestion(
                titre,
                question.getEnonce(),
                question.getChoix()
        );
    }

    private void validerReponse() {

        // AJOUT : empêcher les validations multiples
        if (termine || questionValidee || questions.isEmpty()) {
            return;
        }

        int selection = vue.getIndiceSelectionne();

        if (selection == -1) {

            vue.afficherMessage(
                "Sélectionnez une réponse avant de valider.");

            return;
        }

        QCM question = questions.get(indiceQuestion);

        boolean correcte = question.verifierReponse(selection);

        // AJOUT : comptabilisation du résultat
        questionValidee = true;

        if (correcte) {
            bonnesReponses++;
        }

        String message = correcte
                ? "Bonne réponse !"
                : "Mauvaise réponse.\nBonne réponse : "
                        + question.getBonneReponse();

        message += "\n" + question.getExplication();

        boolean resteDesQuestions =
                indiceQuestion < questions.size() - 1;

        if (!resteDesQuestions) {

            // AJOUT : récupérer le score final du QCM
            termine = true;

            message += "\n\nQCM terminé !";

            message += "\nRésultat : "
                    + bonnesReponses
                    + "/" + questions.size();
        }

        vue.afficherCorrection(
                message,
                resteDesQuestions
        );

        // AJOUT : transmettre le résultat à l'application
        if (termine) {

            finQCM.accept(
                    bonnesReponses,
                    questions.size()
            );
        }
    }

    private void questionSuivante() {

        // MODIFICATION : vérifier que la question précédente
        // a été validée
        if (questionValidee
                && !termine
                && indiceQuestion < questions.size() - 1) {

            indiceQuestion++;

            afficherQuestion();
        }
    }

    // AJOUT : connaître l'état du QCM
    public boolean estTermine() {
        return termine;
    }
}