package apprentissage.exercices;

import javax.swing.JFrame;

public class TestInterfaceQCM {

    public static void main(String[] args) {

            JFrame fenetre = new JFrame("QCM");

            fenetre.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            fenetre.setContentPane(
                new PanelQCM(BanqueQCM.getQuestions())
            );

            fenetre.setSize(650, 450);
            fenetre.setVisible(true);
    }
}