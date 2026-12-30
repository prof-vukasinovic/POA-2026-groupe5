package scores;

import java.util.ArrayList;
import java.util.List;

public class GestionScores {

    private List<Score> scores;

    public GestionScores() {

        scores = new ArrayList<>();
    }

    // Ajouter un score
    public void ajouterScore(Score score) {

        if (score == null) {

            throw new IllegalArgumentException(
                    "Le score ne peut pas être nul.");
        }

        scores.add(score);
    }

    // Récupérer les scores d'un profil
    public List<Score> getScoresProfil(int idProfil) {

        List<Score> resultats = new ArrayList<>();

        for (Score score : scores) {

            if (score.getIdProfil() == idProfil) {

                resultats.add(score);
            }
        }

        return resultats;
    }

    // Nombre de QCM réalisés
    public int getNombreQCM(int idProfil) {

        return getScoresProfil(idProfil).size();
    }

    // Nombre total de bonnes réponses
    public int getTotalBonnesReponses(int idProfil) {

        int total = 0;

        for (Score score : getScoresProfil(idProfil)) {

            total += score.getBonnesReponses();
        }

        return total;
    }

    // Moyenne des résultats
    public double getMoyenne(int idProfil) {

        List<Score> resultats = getScoresProfil(idProfil);

        if (resultats.isEmpty()) {

            return 0;
        }

        double total = 0;

        for (Score score : resultats) {

            total += score.getPourcentage();
        }

        return total / resultats.size();
    }

    // Récupérer l'ensemble des scores
    public List<Score> getTousLesScores() {

        return new ArrayList<>(scores);
    }

    // Supprimer tous les scores associés à un profil
    public void supprimerScoresProfil(int idProfil) {

        scores.removeIf(
                score -> score.getIdProfil() == idProfil
        );
    }
}