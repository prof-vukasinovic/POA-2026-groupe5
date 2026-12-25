package test;

import java.io.IOException;

import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

import controller.ControleurQCM;
import model.BanqueQCM;
import view.PanelQCM;

public class TestInterfaceQCM {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(TestInterfaceQCM::ouvrir);
    }

    private static void ouvrir() {
        try {
            PanelQCM vue = new PanelQCM();
            new ControleurQCM(BanqueQCM.chargerQuestions(), vue);

            JFrame fenetre = new JFrame("QCM");
            fenetre.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            fenetre.setContentPane(vue);
            fenetre.setSize(650, 450);
            fenetre.setLocationRelativeTo(null);
            fenetre.setVisible(true);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(null, e.getMessage(), "Erreur de chargement",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
}
