package apprentissage.exercices;

import java.util.List;
import java.util.Scanner;

public class TestQCM {

    public static void main(String[] args) {

    	List<QCM> questions = BanqueQCM.getQuestions();

    	if (questions.isEmpty()) {
    	    System.out.println("Aucune question disponible.");
    	    return;
    	}

        Scanner scanner = new Scanner(System.in);
        int score = 0;

        for (int i = 0; i < questions.size(); i++) {

            QCM question = questions.get(i);

            System.out.println("\nQuestion " + (i + 1));
            System.out.println(question.getEnonce());

            for (int j = 0; j < question.getChoix().size(); j++) {
                System.out.println(
                    (j + 1) + ". " + question.getChoix().get(j)
                );
            }

            int reponse = 0;
            boolean reponseValide = false;

            while (!reponseValide) {

                System.out.print("Votre réponse : ");

                if (scanner.hasNextInt()) {
                    reponse = scanner.nextInt();

                    if (reponse >= 1
                            && reponse <= question.getChoix().size()) {
                        reponseValide = true;
                    } else {
                        System.out.println("Ce choix n'existe pas.");
                    }
                } else {
                    System.out.println("Veuillez saisir un nombre entier.");
                    scanner.next();
                }
            }

            if (question.verifierReponse(reponse - 1)) {
                System.out.println("Bonne réponse !");
                score++;
            } else {
                System.out.println("Mauvaise réponse.");
            }

            System.out.println(question.getExplication());
        }

        System.out.println("\nQuiz terminé !");
        System.out.println("Votre score : " + score + "/" + questions.size());

        scanner.close();
    }
}