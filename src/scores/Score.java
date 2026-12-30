package scores;

import java.time.LocalDateTime;

public class Score {


    private int idProfil;
    private int bonnesReponses;
    private int nombreQuestions;
    private LocalDateTime date;


    public Score(int idProfil, int bonnesReponses, int nombreQuestions) {

        if (bonnesReponses < 0 || nombreQuestions <= 0
                || bonnesReponses > nombreQuestions) {
            throw new IllegalArgumentException("Score invalide.");
        }

        this.idProfil = idProfil;
        this.bonnesReponses = bonnesReponses;
        this.nombreQuestions = nombreQuestions;
        this.date = LocalDateTime.now();
    }


    public int getIdProfil() {
        return idProfil;
    }


    public int getBonnesReponses() {
        return bonnesReponses;
    }

 
    public int getNombreQuestions() {
        return nombreQuestions;
    }

    public LocalDateTime getDate() {
        return date;
    }

    public double getPourcentage() {
        return (double) bonnesReponses / nombreQuestions * 100;
    }

    @Override
    public String toString() {
        return "Profil : " + idProfil
                + " | Résultat : " + bonnesReponses
                + "/" + nombreQuestions
                + " | Réussite : " + String.format("%.1f", getPourcentage())
                + "% | Date : " + date;
    }
}