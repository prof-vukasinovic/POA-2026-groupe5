package scores;

import java.time.LocalDateTime;

public class Score {

    private int idProfil;
    private int bonnesReponses;
    private int nombreQuestions;
    private LocalDateTime date;

    // AJOUT : informations permettant d'identifier un exercice
    private int niveau;
    private String typeExercice;
    private String idExercice;

    // Constructeur conservé pour les anciens tests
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

    // AJOUT : constructeur permettant d'identifier
    // le niveau et l'exercice effectué
    public Score(int idProfil, int bonnesReponses,
                 int nombreQuestions, int niveau,
                 String typeExercice, String idExercice) {

        this(idProfil, bonnesReponses, nombreQuestions);

        if (niveau < 1 || typeExercice == null
                || typeExercice.isBlank()
                || idExercice == null
                || idExercice.isBlank()) {

            throw new IllegalArgumentException(
                    "Activité ou niveau invalide.");
        }

        this.niveau = niveau;
        this.typeExercice = typeExercice;
        this.idExercice = idExercice;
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

    // AJOUT : récupération du niveau
    public int getNiveau() {
        return niveau;
    }

    // AJOUT : récupération du type d'exercice
    public String getTypeExercice() {
        return typeExercice;
    }

    // AJOUT : récupération de l'identifiant de l'exercice
    public String getIdExercice() {
        return idExercice;
    }

    // AJOUT : vérifier si le score correspond à
    // un exercice identifiable
    public boolean estIdentifie() {

        return niveau > 0
                && typeExercice != null
                && !typeExercice.isBlank()
                && idExercice != null
                && !idExercice.isBlank();
    }

    @Override
    public String toString() {

        return "Profil : " + idProfil
                + " | Résultat : " + bonnesReponses
                + "/" + nombreQuestions
                + " | Réussite : "
                + String.format("%.1f", getPourcentage())
                + "% | Date : " + date;
    }
}