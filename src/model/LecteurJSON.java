package model;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

final class LecteurJSON {

    private static final int PROFONDEUR_MAX = 50;

    private final String texte;
    private int position = 0;
    private int profondeur = 0;

    private LecteurJSON(String texte) {
        this.texte = texte;
    }

    static Object lire(String texte) {
        LecteurJSON lecteur = new LecteurJSON(texte);
        Object valeur = lecteur.valeur();
        lecteur.sauterBlancs();
        if (lecteur.position < texte.length()) {
            throw lecteur.erreur("texte en trop après la fin");
        }
        return valeur;
    }

    private Object valeur() {
        sauterBlancs();
        if (position >= texte.length()) {
            throw erreur("fin de fichier inattendue");
        }
        char c = texte.charAt(position);
        if (c == '{') {
            return objet();
        }
        if (c == '[') {
            return tableau();
        }
        if (c == '"') {
            return chaine();
        }
        if (c == '-' || (c >= '0' && c <= '9')) {
            return nombre();
        }
        if (texte.startsWith("true", position)) {
            position += 4;
            return Boolean.TRUE;
        }
        if (texte.startsWith("false", position)) {
            position += 5;
            return Boolean.FALSE;
        }
        if (texte.startsWith("null", position)) {
            position += 4;
            return null;
        }
        throw erreur("valeur inattendue");
    }

    private Map<String, Object> objet() {
        entrer();
        Map<String, Object> resultat = new LinkedHashMap<>();
        if (!consommer('}')) {
            do {
                sauterBlancs();
                if (position >= texte.length() || texte.charAt(position) != '"') {
                    throw erreur("nom de champ entre guillemets attendu");
                }
                String cle = chaine();
                exiger(':');
                if (resultat.containsKey(cle)) {
                    throw erreur("champ en double : " + cle);
                }
                resultat.put(cle, valeur());
            } while (consommer(','));
            exiger('}');
        }
        profondeur--;
        return resultat;
    }

    private List<Object> tableau() {
        entrer();
        List<Object> resultat = new ArrayList<>();
        if (!consommer(']')) {
            do {
                resultat.add(valeur());
            } while (consommer(','));
            exiger(']');
        }
        profondeur--;
        return resultat;
    }

    private void entrer() {
        position++;
        if (++profondeur > PROFONDEUR_MAX) {
            throw erreur("trop d'imbrications");
        }
    }

    private String chaine() {
        position++; // guillemet ouvrant
        StringBuilder resultat = new StringBuilder();
        while (position < texte.length()) {
            char c = texte.charAt(position++);
            if (c == '"') {
                return resultat.toString();
            }
            if (c < ' ') {
                throw erreur("retour à la ligne ou tabulation dans un texte (utiliser \\n ou \\t)");
            }
            if (c != '\\') {
                resultat.append(c);
                continue;
            }
            if (position >= texte.length()) {
                break;
            }
            char echappe = texte.charAt(position++);
            switch (echappe) {
                case '"':
                case '\\':
                case '/':
                    resultat.append(echappe);
                    break;
                case 'n':
                    resultat.append('\n');
                    break;
                case 't':
                    resultat.append('\t');
                    break;
                case 'r':
                    resultat.append('\r');
                    break;
                case 'b':
                    resultat.append('\b');
                    break;
                case 'f':
                    resultat.append('\f');
                    break;
                case 'u':
                    resultat.append(unicode());
                    break;
                default:
                    throw erreur("échappement inconnu \\" + echappe);
            }
        }
        throw erreur("texte non terminé");
    }

    private char unicode() {
        if (position + 4 > texte.length()) {
            throw erreur("code \\u incomplet");
        }
        String code = texte.substring(position, position + 4);
        if (!code.matches("[0-9a-fA-F]{4}")) {
            throw erreur("code \\u incorrect");
        }
        position += 4;
        return (char) Integer.parseInt(code, 16);
    }

    private Double nombre() {
        int debut = position;
        while (position < texte.length() && "+-.eE0123456789".indexOf(texte.charAt(position)) >= 0) {
            position++;
        }
        try {
            return Double.valueOf(texte.substring(debut, position));
        } catch (NumberFormatException e) {
            throw erreur("nombre incorrect");
        }
    }

    private void sauterBlancs() {
        while (position < texte.length() && " \t\r\n".indexOf(texte.charAt(position)) >= 0) {
            position++;
        }
    }

    private boolean consommer(char attendu) {
        sauterBlancs();
        if (position < texte.length() && texte.charAt(position) == attendu) {
            position++;
            return true;
        }
        return false;
    }

    private void exiger(char attendu) {
        if (!consommer(attendu)) {
            throw erreur("'" + attendu + "' attendu");
        }
    }

    private IllegalArgumentException erreur(String message) {
        int ligne = 1;
        for (int i = 0; i < Math.min(position, texte.length()); i++) {
            if (texte.charAt(i) == '\n') {
                ligne++;
            }
        }
        return new IllegalArgumentException("ligne " + ligne + " : " + message);
    }
}
