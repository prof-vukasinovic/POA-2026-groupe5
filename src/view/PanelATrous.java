package view;

import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;

public class PanelATrous extends PanelExercice {

    private static final long serialVersionUID = 1L;

    private JPanel panneauChamps;
    private List<JTextField> champs;

    public PanelATrous() {
        zoneCode.setEditable(false);
    }

    @Override
    protected JPanel creerZoneReponse() {
        panneauChamps = new JPanel(new GridLayout(0, 2, 5, 5));
        champs = new ArrayList<>();
        return panneauChamps;
    }

    @Override
    public void afficherExercice(String titre, String texte, String code) {
        super.afficherExercice(titre, texte, code);

        champs.clear();
        panneauChamps.removeAll();

        int nombreTrous = code.split("___", -1).length - 1;
        for (int i = 1; i <= nombreTrous; i++) {
            JTextField champ = new JTextField();
            champs.add(champ);
            panneauChamps.add(new JLabel("Trou " + i + " :"));
            panneauChamps.add(champ);
        }
        revalidate();
        repaint();
    }

    @Override
    public List<String> getReponses() {
        List<String> reponses = new ArrayList<>();
        for (JTextField champ : champs) {
            reponses.add(champ.getText());
        }
        return reponses;
    }
}
