package apprentissage.exercices;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.ButtonGroup;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;

public class PanelQCM extends JPanel {

    private final List<QCM> questions;
    private int indiceQuestion = 0;

    private boolean reponseValidee = false;

    private final JLabel progression = new JLabel();
    private final JTextArea enonce = new JTextArea();
    private final JPanel panneauChoix = new JPanel();

    private final List<JRadioButton> boutonsChoix = new ArrayList<>();
    private final ButtonGroup groupeChoix = new ButtonGroup();

    private final JButton valider = new JButton("Valider");
    private final JButton suivant = new JButton("Question suivante");

    private final JTextArea correction = new JTextArea();

    public PanelQCM(List<QCM> questions) {

        this.questions = List.copyOf(questions);

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        enonce.setEditable(false);
        enonce.setBackground(getBackground());

        JPanel haut = new JPanel(new BorderLayout(5, 5));
        haut.add(progression, BorderLayout.NORTH);
        haut.add(enonce, BorderLayout.CENTER);

        add(haut, BorderLayout.NORTH);

        panneauChoix.setLayout(new GridLayout(0, 1, 5, 5));
        add(new JScrollPane(panneauChoix), BorderLayout.CENTER);

        correction.setEditable(false);
        correction.setLineWrap(true);
        correction.setWrapStyleWord(true);
        correction.setRows(4);
        correction.setBackground(getBackground());

        JPanel boutons = new JPanel();
        boutons.add(valider);
        boutons.add(suivant);

        JPanel bas = new JPanel(new BorderLayout(5, 5));
        bas.add(new JScrollPane(correction), BorderLayout.CENTER);
        bas.add(boutons, BorderLayout.SOUTH);

        add(bas, BorderLayout.SOUTH);

        valider.addActionListener(e -> validerReponse());
        suivant.addActionListener(e -> questionSuivante());

        afficherQuestion();
    }

    private void afficherQuestion() {

        reponseValidee = false;

        for (JRadioButton bouton : boutonsChoix) {
            groupeChoix.remove(bouton);
        }

        boutonsChoix.clear();
        panneauChoix.removeAll();

        QCM question = questions.get(indiceQuestion);

        progression.setText(
            "Question " + (indiceQuestion + 1) + "/" + questions.size()
        );

        enonce.setText(question.getEnonce());
        correction.setText("");

        for (String choix : question.getChoix()) {

            JRadioButton bouton = new JRadioButton(choix);

            groupeChoix.add(bouton);
            boutonsChoix.add(bouton);
            panneauChoix.add(bouton);
        }

        valider.setEnabled(true);
        suivant.setEnabled(false);

        panneauChoix.revalidate();
        panneauChoix.repaint();
    }

    private void validerReponse() {

        if (reponseValidee) {
            return;
        }

        int indiceSelection = -1;

        for (int i = 0; i < boutonsChoix.size(); i++) {
            if (boutonsChoix.get(i).isSelected()) {
                indiceSelection = i;
                break;
            }
        }

        if (indiceSelection == -1) {
            correction.setText("Sélectionnez une réponse avant de valider.");
            return;
        }

        QCM question = questions.get(indiceQuestion);

        if (question.verifierReponse(indiceSelection)) {
            correction.setText("Bonne réponse !");
        } else {
            correction.setText("Mauvaise réponse.\nBonne réponse : "+ question.getChoix().get(question.getIndiceBonneReponse()));
        }

        correction.append("\n" + question.getExplication());

        reponseValidee = true;
        valider.setEnabled(false);

        for (JRadioButton bouton : boutonsChoix) {
            bouton.setEnabled(false);
        }

        if (indiceQuestion < questions.size() - 1) {
            suivant.setEnabled(true);
        } else {
            correction.append("\n\nQCM terminé !");
        }
    }

    private void questionSuivante() {

        if (!reponseValidee || indiceQuestion >= questions.size() - 1) {
            return;
        }

        indiceQuestion++;
        afficherQuestion();
    }
}