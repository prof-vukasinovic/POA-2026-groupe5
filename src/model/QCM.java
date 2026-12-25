package model;

import java.util.List;

public class QCM extends Exercice {

    private final List<String> choix;
    private final int indiceBonneReponse;
    private final String explication;

    public QCM(String id, String enonce, int niveau, List<String> choix,
            int indiceBonneReponse, String explication) {

        super(id, enonce, niveau);

        if (choix == null || choix.size() < 2) {
            throw new IllegalArgumentException("Le QCM " + id + " doit avoir au moins 2 choix.");
        }
        if (indiceBonneReponse < 0 || indiceBonneReponse >= choix.size()) {
            throw new IllegalArgumentException("Bonne réponse hors limites pour le QCM " + id + ".");
        }

        this.choix = List.copyOf(choix);
        this.indiceBonneReponse = indiceBonneReponse;
        this.explication = explication == null ? "" : explication;
    }

    public List<String> getChoix() {
        return choix;
    }

    public int getIndiceBonneReponse() {
        return indiceBonneReponse;
    }

    public String getBonneReponse() {
        return choix.get(indiceBonneReponse);
    }

    public String getExplication() {
        return explication;
    }

    public boolean verifierReponse(int indiceReponse) {
        return indiceReponse == indiceBonneReponse;
    }
}
