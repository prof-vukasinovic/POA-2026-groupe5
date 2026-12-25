package view;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;

public class PanelQCM extends JPanel {

    private static final long serialVersionUID = 1L;

    private final JLabel progression = new JLabel();
    private final JTextArea enonce = new JTextArea();
    private final JPanel panneauChoix = new JPanel(new GridLayout(0, 1, 5, 5));
    private final List<JRadioButton> boutonsChoix = new ArrayList<>();
    private ButtonGroup groupeChoix = new ButtonGroup();
    private final JTextArea correction = new JTextArea(4, 0);
    private final JButton valider = new JButton("Valider");
    private final JButton suivant = new JButton("Question suivante");

    public PanelQCM() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        configurerTexte(enonce);
        configurerTexte(correction);

        JPanel haut = new JPanel(new BorderLayout(5, 5));
        haut.add(progression, BorderLayout.NORTH);
        haut.add(enonce, BorderLayout.CENTER);
        add(haut, BorderLayout.NORTH);

        add(new JScrollPane(panneauChoix), BorderLayout.CENTER);

        JPanel boutons = new JPanel();
        boutons.add(valider);
        boutons.add(suivant);

        JPanel bas = new JPanel(new BorderLayout(5, 5));
        bas.add(new JScrollPane(correction), BorderLayout.CENTER);
        bas.add(boutons, BorderLayout.SOUTH);
        add(bas, BorderLayout.SOUTH);

        valider.setEnabled(false);
        suivant.setEnabled(false);
    }

    private void configurerTexte(JTextArea zone) {
        zone.setEditable(false);
        zone.setLineWrap(true);
        zone.setWrapStyleWord(true);
        zone.setBackground(getBackground());
    }

    public void afficherQuestion(String titre, String texte, List<String> choix) {
        progression.setText(titre);
        enonce.setText(texte);
        correction.setText("");

        boutonsChoix.clear();
        panneauChoix.removeAll();
        groupeChoix = new ButtonGroup();

        for (String libelle : choix) {
            JRadioButton bouton = new JRadioButton(libelle);
            groupeChoix.add(bouton);
            boutonsChoix.add(bouton);
            panneauChoix.add(bouton);
        }

        valider.setEnabled(true);
        suivant.setEnabled(false);
        panneauChoix.revalidate();
        panneauChoix.repaint();
    }

    public int getIndiceSelectionne() {
        for (int i = 0; i < boutonsChoix.size(); i++) {
            if (boutonsChoix.get(i).isSelected()) {
                return i;
            }
        }
        return -1;
    }

    public void afficherMessage(String message) {
        correction.setText(message);
    }

    public void afficherCorrection(String message, boolean resteDesQuestions) {
        afficherMessage(message);
        valider.setEnabled(false);
        for (JRadioButton bouton : boutonsChoix) {
            bouton.setEnabled(false);
        }
        suivant.setEnabled(resteDesQuestions);
    }

    public void ajouterEcouteurValider(ActionListener ecouteur) {
        valider.addActionListener(ecouteur);
    }

    public void ajouterEcouteurSuivant(ActionListener ecouteur) {
        suivant.addActionListener(ecouteur);
    }
}
