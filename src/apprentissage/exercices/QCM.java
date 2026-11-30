package apprentissage.exercices;

import java.util.List;

public class QCM extends Exercice {

    private final List<String> choix;
    private final int indiceBonneReponse;
    private final String explication;

    public QCM(String id, String enonce, int niveau, List<String> choix, int indiceBonneReponse, String explication) {

     super(id, enonce, niveau);

     this.choix = List.copyOf(choix);
     this.indiceBonneReponse = indiceBonneReponse;
     this.explication = explication;
    }

    public List<String> getChoix() {
        return choix;
    }

    public int getIndiceBonneReponse() {
        return indiceBonneReponse;
    }

    public String getExplication() {
        return explication;
    }
    
    public boolean verifierReponse(int indiceReponse) {
        return indiceReponse == indiceBonneReponse;
    }
}