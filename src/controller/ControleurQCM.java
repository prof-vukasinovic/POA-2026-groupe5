package controller;

import java.util.List;

// AJOUT : permet de transmettre les deux valeurs du score
import java.util.function.BiConsumer;

import model.QCM;
import view.PanelQCM;

public class ControleurQCM {

    private final List<QCM> questions;
    private final PanelQCM vue;
    private int indiceQuestion = 0;

    // AJOUT : compteur de bonnes réponses
    private int bonnesReponses = 0;

    // AJOUT : empêcher de valider plusieurs fois une réponse
    private boolean reponseValidee = false;

    // AJOUT : indiquer si le QCM est terminé
    private boolean termine = false;

    // AJOUT : action exécutée à la fin du QCM
    private final BiConsumer<Integer, Integer> actionFin;

    // MODIFICATION : conserver le constructeur original
    // pour assurer la compatibilité avec TestInterfaceQCM
    public ControleurQCM(List<QCM> questions, PanelQCM vue) {

        this(questions, vue, (bonnes, total) -> {});
    }

    // AJOUT : constructeur permettant de transmettre le score
    public ControleurQCM(
            List<QCM> questions,
            PanelQCM vue,
            BiConsumer<Integer, Integer> actionFin) {

        this.questions = List.copyOf(questions);
        this.vue = vue;

        this.actionFin = actionFin;

        vue.ajouterEcouteurValider(e -> validerReponse());
        vue.ajouterEcouteurSuivant(e -> questionSuivante());

        if (this.questions.isEmpty()) {

            vue.afficherMessage("Aucune question disponible.");

        } else {

            afficherQuestion();
        }
    }

    private void afficherQuestion() {

        // AJOUT : autoriser la validation de la nouvelle question
        reponseValidee = false;

        QCM question = questions.get(indiceQuestion);

        String titre = "Niveau " + question.getNiveau()
                + " - Question "
                + (indiceQuestion + 1)
                + "/" + questions.size();

        vue.afficherQuestion(
                titre,
                question.getEnonce(),
                question.getChoix());
    }

    private void validerReponse() {

        // AJOUT : éviter les validations multiples
        if (termine || reponseValidee || questions.isEmpty()) {

            return;
        }

        int selection = vue.getIndiceSelectionne();

        if (selection == -1) {

            vue.afficherMessage(
                    "Sélectionnez une réponse avant de valider.");

            return;
        }

        QCM question = questions.get(indiceQuestion);

        // MODIFICATION : vérifier la réponse et calculer le score
        boolean correcte = question.verifierReponse(selection);

        String message;

        if (correcte) {

            bonnesReponses++;

            message = "Bonne réponse !";

        } else {

            message = "Mauvaise réponse.\nBonne réponse : "
                    + question.getBonneReponse();
        }

        // AJOUT : empêcher une seconde validation
        reponseValidee = true;

        message += "\n" + question.getExplication();

        boolean resteDesQuestions =
                indiceQuestion < questions.size() - 1;

        if (!resteDesQuestions) {

            // AJOUT : marquer le QCM comme terminé
            termine = true;

            message += "\n\nQCM terminé !";

            // AJOUT : afficher le score final
            message += "\nScore final : "
                    + bonnesReponses
                    + "/" + questions.size();
        }

        vue.afficherCorrection(
                message, resteDesQuestions);

        // AJOUT : transmettre le résultat à GestionApplication
        // par l'intermédiaire de FenetrePrincipale
        if (termine) {

            actionFin.accept(
                    bonnesReponses,
                    questions.size());
        }
    }

    private void questionSuivante() {

        // MODIFICATION : vérifier que la question a été validée
        if (!termine
                && reponseValidee
                && indiceQuestion < questions.size() - 1) {

            indiceQuestion++;

            afficherQuestion();
        }
    }

    // AJOUT : récupérer le nombre de bonnes réponses
    public int getBonnesReponses() {

        return bonnesReponses;
    }

    // AJOUT : récupérer le nombre total de questions
    public int getNombreQuestions() {

        return questions.size();
    }

    // AJOUT : vérifier si le QCM est terminé
    public boolean estTermine() {

        return termine;
    }
}