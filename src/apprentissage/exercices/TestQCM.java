package apprentissage.exercices;

import java.util.List;

public class TestQCM {

    public static void main(String[] args) {

        QCM question = new QCM("qcm-001","Quel type permet de stocker un entier ?",1,List.of("String", "int", "boolean"),1,"Le type int permet de stocker un nombre entier.");

        System.out.println(question.getEnonce());

        for (int i = 0; i < question.getChoix().size(); i++) {
            System.out.println(
                (i + 1) + ". " + question.getChoix().get(i)
            );
        }
    }
}