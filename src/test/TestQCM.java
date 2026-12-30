package test;

import java.io.IOException;
import java.util.List;
import java.util.Scanner;

import model.BanqueQCM;
import model.Niveau;
import model.QCM;

public class TestQCM {

    public static void main(String[] args) {
        List<Niveau> niveaux;
        try {
            niveaux = BanqueQCM.chargerNiveaux();
        } catch (IOException e) {
            System.out.println(e.getMessage());
            return;
        }

        Scanner scanner = new Scanner(System.in);
        int score = 0;
        int total = 0;

        for (Niveau niveau : niveaux) {
            System.out.println("\n=== " + niveau + " ===");

            for (QCM question : niveau.getExercices(QCM.class)) {
                System.out.println("\n" + question.getEnonce());
                for (int j = 0; j < question.getChoix().size(); j++) {
                    System.out.println((j + 1) + ". " + question.getChoix().get(j));
                }

                int reponse = lireChoix(scanner, question.getChoix().size());
                if (reponse == -1) {
                    System.out.println("\nSaisie interrompue.");
                    return;
                }

                total++;
                if (question.verifierReponse(reponse - 1)) {
                    System.out.println("Bonne réponse !");
                    score++;
                } else {
                    System.out.println("Mauvaise réponse. Bonne réponse : " + question.getBonneReponse());
                }
                System.out.println(question.getExplication());
            }
        }

        System.out.println("\nQuiz terminé !");
        System.out.println("Votre score : " + score + "/" + total);
    }

    /** @return un numéro entre 1 et max, ou -1 si la saisie est fermée */
    private static int lireChoix(Scanner scanner, int max) {
        while (true) {
            System.out.print("Votre réponse : ");
            if (!scanner.hasNext()) {
                return -1;
            }
            if (!scanner.hasNextInt()) {
                System.out.println("Veuillez saisir un nombre entier.");
                scanner.next();
                continue;
            }
            int choix = scanner.nextInt();
            if (choix >= 1 && choix <= max) {
                return choix;
            }
            System.out.println("Ce choix n'existe pas.");
        }
    }
}
