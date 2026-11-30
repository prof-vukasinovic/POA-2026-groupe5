package apprentissage.exercices;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class BanqueQCM {

    public static List<QCM> getQuestions() {

        List<QCM> questions = new ArrayList<>();

        try {
            	List<String> lignes = Files.readAllLines(
                Path.of("questions.txt"),
                StandardCharsets.UTF_8
            );

            for (int i = 0; i < lignes.size(); i++) {

                String ligne = lignes.get(i);

                if (ligne.isBlank()) {
                    continue;
                }

                String[] champs = ligne.split(";", -1);

                int niveau = Integer.parseInt(champs[2].trim());
                List<String> choix = List.of(champs[3].split("\\|"));
                int indice = Integer.parseInt(champs[4].trim());

                if (indice < 0 || indice >= choix.size()) {
                   System.out.println("Ligne " + (i + 1) + " : indice incorrect.");
                   continue;
                }

                QCM question = new QCM(champs[0],champs[1],niveau,choix,indice,champs[5]);

               questions.add(question);
            }

        } catch (IOException e) {
            System.out.println("Impossible de lire questions.txt : " + e.getMessage());
        }

        return questions;
    }
}