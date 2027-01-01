package scores;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import utilisateurs.ProfilUtilisateur;

public class GestionScores {

    private List<Score> scores;

    // AJOUT : pourcentage nécessaire pour réussir un niveau
    public static final double SEUIL_REUSSITE = 75.0;

    // AJOUT : identification du type QCM
    public static final String TYPE_QCM = "QCM";

    public GestionScores() {
        scores = new ArrayList<>();
    }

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

    // AJOUT : identifier les scores correspondant aux QCM
    private boolean estQCM(Score score) {

        return !score.estIdentifie()
                || TYPE_QCM.equals(score.getTypeExercice());
    }

    // MODIFICATION : compter uniquement les QCM
    public int getNombreQCM(int idProfil) {

        int nombre = 0;

        for (Score score : getScoresProfil(idProfil)) {

            if (estQCM(score)) {
                nombre++;
            }
        }

        return nombre;
    }

    // Nombre total de bonnes réponses dans l'historique
    public int getTotalBonnesReponses(int idProfil) {

        int total = 0;

        for (Score score : getScoresProfil(idProfil)) {
            total += score.getBonnesReponses();
        }

        return total;
    }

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

    public List<Score> getTousLesScores() {
        return new ArrayList<>(scores);
    }

    public void supprimerScoresProfil(int idProfil) {

        scores.removeIf(score ->
                score.getIdProfil() == idProfil);
    }


    // ===================================================
    // AJOUT : GESTION DES EXERCICES REJOUÉS
    // ===================================================

    // Clé permettant d'identifier une activité de manière unique
    private record CleActivite(
            int niveau,
            String type,
            String id) {
    }

    // Calculer les points en conservant uniquement
    // le meilleur score de chaque activité
    public int getPointsClassement(int idProfil) {

        Map<CleActivite, Integer> meilleursScores =
                new HashMap<>();

        for (Score score : getScoresProfil(idProfil)) {

            // Les anciens scores sans identifiant
            // restent dans l'historique
            if (!score.estIdentifie()) {
                continue;
            }

            CleActivite cle = new CleActivite(
                    score.getNiveau(),
                    score.getTypeExercice(),
                    score.getIdExercice()
            );

            // Conserver uniquement le meilleur résultat
            meilleursScores.merge(
                    cle,
                    score.getBonnesReponses(),
                    Math::max
            );
        }

        int total = 0;

        for (int points : meilleursScores.values()) {
            total += points;
        }

        return total;
    }


    // ===================================================
    // AJOUT : GESTION DE LA PROGRESSION
    // ===================================================

    // Récupérer le meilleur pourcentage obtenu
    // au QCM d'un niveau
    public double getMeilleurPourcentageQCM(
            int idProfil, int niveau) {

        double meilleur = 0;

        for (Score score : getScoresProfil(idProfil)) {

            if (score.estIdentifie()
                    && score.getNiveau() == niveau
                    && TYPE_QCM.equals(score.getTypeExercice())
                    && ("niveau-" + niveau)
                            .equals(score.getIdExercice())) {

                meilleur = Math.max(
                        meilleur,
                        score.getPourcentage()
                );
            }
        }

        return meilleur;
    }

    // Vérifier si un niveau est réussi
    public boolean niveauReussi(int idProfil, int niveau) {

        return getMeilleurPourcentageQCM(idProfil, niveau)
                >= SEUIL_REUSSITE;
    }

    // Vérifier si l'utilisateur peut accéder à un niveau
    public boolean niveauAccessible(
            int idProfil,
            int niveau,
            List<Integer> niveaux) {

        List<Integer> ordre = niveaux.stream()
                .distinct()
                .sorted()
                .toList();

        if (!ordre.contains(niveau)) {
            return false;
        }

        // Tous les niveaux précédents doivent être réussis
        for (int precedent : ordre) {

            if (precedent == niveau) {
                return true;
            }

            if (!niveauReussi(idProfil, precedent)) {
                return false;
            }
        }

        return false;
    }


    // ===================================================
    // AJOUT : CLASSEMENT DES UTILISATEURS
    // ===================================================

    // Représentation d'une ligne du classement
    public record EntreeClassement(
            int rang,
            String pseudo,
            int points) {
    }

    public List<EntreeClassement> getClassement(
            List<ProfilUtilisateur> profils) {

        List<ProfilUtilisateur> ordre =
                new ArrayList<>(profils);

        // Trier les profils par nombre de points décroissant
        ordre.sort(
                Comparator.comparingInt(
                        (ProfilUtilisateur profil) ->
                                getPointsClassement(profil.getId()))
                        .reversed()
                        .thenComparing(
                                ProfilUtilisateur::getPseudo,
                                String.CASE_INSENSITIVE_ORDER)
                        .thenComparingInt(
                                ProfilUtilisateur::getId)
        );

        List<EntreeClassement> classement =
                new ArrayList<>();

        int rang = 0;
        int pointsPrecedents = -1;

        for (int i = 0; i < ordre.size(); i++) {

            ProfilUtilisateur profil = ordre.get(i);

            int points = getPointsClassement(profil.getId());

            // MODIFICATION du rang seulement si les points
            // sont différents de ceux du profil précédent
            if (i == 0 || points != pointsPrecedents) {
                rang = i + 1;
            }

            classement.add(
                    new EntreeClassement(
                            rang,
                            profil.getPseudo(),
                            points
                    )
            );

            pointsPrecedents = points;
        }

        return classement;
    }
}