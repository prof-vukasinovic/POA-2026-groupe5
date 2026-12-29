package view;

import java.util.List;

import javax.swing.JLabel;
import javax.swing.JPanel;

public class PanelCorrection extends PanelExercice {

    private static final long serialVersionUID = 1L;

    @Override
    protected JPanel creerZoneReponse() {
        JPanel panneau = new JPanel();
        panneau.add(new JLabel("Corrige le code directement dans la zone ci-dessus."));
        return panneau;
    }

    @Override
    public List<String> getReponses() {
        return List.of(zoneCode.getText());
    }
}
