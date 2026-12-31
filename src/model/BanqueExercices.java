package model;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;


public class BanqueExercices {

    public static final Path FICHIER_TROUS = Path.of("data", "exercices_a_trous.json");
    public static final Path FICHIER_CORRECTIONS = Path.of("data", "exercices_correction.json");

    public static List<ExerciceCode> chargerTrous(Path fichier) throws IOException {
        List<ExerciceCode> exercices = new ArrayList<>();
        try {
            for (Object element : lireTableau(fichier)) {
                Map<?, ?> o = (Map<?, ?>) element;

                List<String> reponses = new ArrayList<>();
                for (Object reponse : (List<?>) champ(o, "reponses")) {
                    reponses.add((String) reponse);
                }

                exercices.add(new ExerciceATrous(texte(o, "id"), texte(o, "enonce"), entier(o, "niveau"),
                        texte(o, "code"), reponses, texte(o, "indice"), texte(o, "explication")));
            }
        } catch (IllegalArgumentException | ClassCastException e) {
            throw new IOException(fichier + " mal formé : " + e.getMessage(), e);
        }
        return exercices;
    }

    public static List<ExerciceCode> chargerCorrections(Path fichier) throws IOException {
        List<ExerciceCode> exercices = new ArrayList<>();
        try {
            for (Object element : lireTableau(fichier)) {
                Map<?, ?> o = (Map<?, ?>) element;
                exercices.add(new ExerciceCorrection(texte(o, "id"), texte(o, "enonce"), entier(o, "niveau"),
                        texte(o, "code"), texte(o, "codeCorrige"), texte(o, "indice"), texte(o, "explication")));
            }
        } catch (IllegalArgumentException | ClassCastException e) {
            throw new IOException(fichier + " mal formé : " + e.getMessage(), e);
        }
        return exercices;
    }

    private static List<?> lireTableau(Path fichier) throws IOException {
        if (!Files.exists(fichier)) {
            throw new IOException("Fichier introuvable : " + fichier.toAbsolutePath());
        }
        return (List<?>) LecteurJSON.lire(Files.readString(fichier));
    }

    private static Object champ(Map<?, ?> objet, String nom) {
        Object valeur = objet.get(nom);
        if (valeur == null) {
            throw new IllegalArgumentException("champ \"" + nom + "\" manquant");
        }
        return valeur;
    }

    private static String texte(Map<?, ?> objet, String nom) {
        return (String) champ(objet, nom);
    }

    private static int entier(Map<?, ?> objet, String nom) {
        return ((Double) champ(objet, nom)).intValue();
    }
}
