package model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Niveau {

    private final int id;
    private final String titre;
    private final String notion;
    private final List<Exercice> exercices = new ArrayList<>();

    public Niveau(int id, String titre, String notion) {
        if (id < 1) {
            throw new IllegalArgumentException("Le numéro d'un niveau commence à 1.");
        }
        if (titre == null || titre.isBlank() || notion == null || notion.isBlank()) {
            throw new IllegalArgumentException("Titre ou notion vide pour le niveau " + id + ".");
        }
        this.id = id;
        this.titre = titre;
        this.notion = notion;
    }

    public void ajouterExercice(Exercice exercice) {
        if (exercice.getNiveau() != id) {
            throw new IllegalArgumentException("L'exercice " + exercice.getId()
                    + " est de niveau " + exercice.getNiveau() + ", pas " + id + ".");
        }
        for (Exercice existant : exercices) {
            if (existant.getId().equals(exercice.getId())) {
                throw new IllegalArgumentException("Id en double : " + exercice.getId());
            }
        }
        exercices.add(exercice);
    }

    public int getId() {
        return id;
    }

    public String getTitre() {
        return titre;
    }

    public String getNotion() {
        return notion;
    }

    /** Tous les exercices du niveau (liste non modifiable). */
    public List<Exercice> getExercices() {
        return Collections.unmodifiableList(exercices);
    }

    /** Les exercices d'un type donné, par exemple getExercices(QCM.class). */
    public <T extends Exercice> List<T> getExercices(Class<T> type) {
        List<T> resultat = new ArrayList<>();
        for (Exercice exercice : exercices) {
            if (type.isInstance(exercice)) {
                resultat.add(type.cast(exercice));
            }
        }
        return resultat;
    }

    @Override
    public String toString() {
        return "Niveau " + id + " : " + titre + " (" + notion + ")";
    }
}
