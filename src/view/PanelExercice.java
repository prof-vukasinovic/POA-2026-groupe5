package view;

import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.event.ActionListener;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;

public abstract class PanelExercice extends JPanel {

    private static final long serialVersionUID = 1L;

    private final JLabel progression = new JLabel();
    private final JTextArea enonce = new JTextArea();
    protected final JTextArea zoneCode = new JTextArea();
    private final JTextArea message = new JTextArea(7, 0);
    private final JButton indice = new JButton("Indice");
    private final JButton valider = new JButton("Valider");
    private final JButton suivant = new JButton("Exercice suivant");

    protected PanelExercice() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        configurerTexte(enonce);
        configurerTexte(message);
        zoneCode.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 14));

        JPanel haut = new JPanel(new BorderLayout(5, 5));
        haut.add(progression, BorderLayout.NORTH);
        haut.add(enonce, BorderLayout.CENTER);
        add(haut, BorderLayout.NORTH);

        add(new JScrollPane(zoneCode), BorderLayout.CENTER);

        JPanel boutons = new JPanel();
        boutons.add(indice);
        boutons.add(valider);
        boutons.add(suivant);

        JPanel bas = new JPanel(new BorderLayout(5, 5));
        bas.add(creerZoneReponse(), BorderLayout.NORTH);
        bas.add(new JScrollPane(message), BorderLayout.CENTER);
        bas.add(boutons, BorderLayout.SOUTH);
        add(bas, BorderLayout.SOUTH);

        activerBoutons(false, false);
    }

    protected abstract JPanel creerZoneReponse();

    public abstract List<String> getReponses();

    public void afficherExercice(String titre, String texte, String code) {
        progression.setText(titre);
        enonce.setText(texte);
        zoneCode.setText(code);
        message.setText("");
        activerBoutons(true, false);
    }

    public void afficherMessage(String texte) {
        message.setText(texte);
        message.setCaretPosition(0);
    }

    public void afficherCorrection(String texte, boolean resteDesExercices) {
        afficherMessage(texte);
        activerBoutons(false, resteDesExercices);
    }

    private void activerBoutons(boolean peutValider, boolean peutContinuer) {
        indice.setEnabled(peutValider);
        valider.setEnabled(peutValider);
        suivant.setEnabled(peutContinuer);
    }

    private void configurerTexte(JTextArea zone) {
        zone.setEditable(false);
        zone.setLineWrap(true);
        zone.setWrapStyleWord(true);
        zone.setBackground(getBackground());
    }

    public void ajouterEcouteurIndice(ActionListener ecouteur) {
        indice.addActionListener(ecouteur);
    }

    public void ajouterEcouteurValider(ActionListener ecouteur) {
        valider.addActionListener(ecouteur);
    }

    public void ajouterEcouteurSuivant(ActionListener ecouteur) {
        suivant.addActionListener(ecouteur);
    }
}