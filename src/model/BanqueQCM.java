package model;

import java.io.IOException;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class BanqueQCM {

    public static final Path FICHIER = Path.of("data", "qcm.json");

    public static List<Niveau> chargerNiveaux() throws IOException {
        return chargerNiveaux(FICHIER);
    }

    public static List<Niveau> chargerNiveaux(Path fichier) throws IOException {
        String contenu;
        try {
            contenu = Files.readString(fichier, StandardCharsets.UTF_8);
        } catch (NoSuchFileException e) {
            throw new IOException("Fichier introuvable : " + fichier.toAbsolutePath(), e);
        } catch (CharacterCodingException e) {
            throw new IOException(fichier + " doit être enregistré en UTF-8.", e);
        } catch (IOException e) {
            throw new IOException("Impossible de lire " + fichier + " : " + e.getMessage(), e);
        }

        if (contenu.startsWith("\uFEFF")) { // BOM ajouté par certains éditeurs Windows
            contenu = contenu.substring(1);
        }

        try {
            return construire(LecteurJSON.lire(contenu));
        } catch (IllegalArgumentException e) {
            throw new IOException(fichier + " mal formé, " + e.getMessage(), e);
        }
    }

    /** Tous les QCM, dans l'ordre des niveaux. */
    public static List<QCM> chargerQuestions() throws IOException {
        List<QCM> questions = new ArrayList<>();
        for (Niveau niveau : chargerNiveaux()) {
            questions.addAll(niveau.getExercices(QCM.class));
        }
        return questions;
    }

    private static List<Niveau> construire(Object racine) {
        Map<?, ?> document = objet(racine, "la racine");
        Map<Integer, Niveau> niveaux = new LinkedHashMap<>();

        for (Object element : liste(document, "niveaux")) {
            Map<?, ?> o = objet(element, "un niveau");
            Niveau niveau = new Niveau(entier(o, "id"), texte(o, "titre"), texte(o, "notion"));
            if (niveaux.put(niveau.getId(), niveau) != null) {
                throw new IllegalArgumentException("niveau " + niveau.getId() + " défini deux fois");
            }
        }

        Set<String> ids = new HashSet<>();
        for (Object element : liste(document, "qcm")) {
            Map<?, ?> o = objet(element, "un QCM");
            String id = texte(o, "id");
            if (!ids.add(id)) {
                throw new IllegalArgumentException("id de QCM en double : " + id);
            }

            Niveau niveau = niveaux.get(entier(o, "niveau"));
            if (niveau == null) {
                throw new IllegalArgumentException("niveau inconnu pour " + id);
            }
            if (!niveau.getNotion().equals(texte(o, "notion"))) {
                throw new IllegalArgumentException("la notion de " + id
                        + " doit être \"" + niveau.getNotion() + "\"");
            }

            List<String> choix = new ArrayList<>();
            for (Object c : liste(o, "choix")) {
                if (!(c instanceof String)) {
                    throw new IllegalArgumentException("les choix de " + id + " doivent être des textes");
                }
                choix.add((String) c);
            }

            niveau.ajouterExercice(new QCM(id, texte(o, "enonce"), niveau.getId(), choix,
                    entier(o, "bonneReponse"), texte(o, "explication")));
        }

        return new ArrayList<>(niveaux.values());
    }

    private static Map<?, ?> objet(Object valeur, String nom) {
        if (!(valeur instanceof Map)) {
            throw new IllegalArgumentException(nom + " doit être un objet { ... }");
        }
        return (Map<?, ?>) valeur;
    }

    private static List<?> liste(Map<?, ?> objet, String champ) {
        Object valeur = objet.get(champ);
        if (!(valeur instanceof List)) {
            throw new IllegalArgumentException("tableau \"" + champ + "\" manquant ou incorrect");
        }
        return (List<?>) valeur;
    }

    private static String texte(Map<?, ?> objet, String champ) {
        Object valeur = objet.get(champ);
        if (!(valeur instanceof String)) {
            throw new IllegalArgumentException("texte \"" + champ + "\" manquant ou incorrect");
        }
        return (String) valeur;
    }

    private static int entier(Map<?, ?> objet, String champ) {
        Object valeur = objet.get(champ);
        if (!(valeur instanceof Double) || (Double) valeur != Math.rint((Double) valeur)) {
            throw new IllegalArgumentException("nombre entier \"" + champ + "\" manquant ou incorrect");
        }
        return ((Double) valeur).intValue();
    }
}
