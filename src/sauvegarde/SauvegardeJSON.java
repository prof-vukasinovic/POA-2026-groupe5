package sauvegarde;

import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;

import scores.Score;
import utilisateurs.ProfilUtilisateur;

// Classe permettant de sauvegarder et charger les données en JSON
public class SauvegardeJSON {

    private static final String FICHIER = "donnees.json";

    private final Gson gson;

    public SauvegardeJSON() {
    	gson = new GsonBuilder()
    	        .setPrettyPrinting()
    	        .registerTypeAdapter(
    	                java.time.LocalDateTime.class,
    	                new com.google.gson.JsonSerializer<java.time.LocalDateTime>() {
    	                    @Override
    	                    public com.google.gson.JsonElement serialize(
    	                            java.time.LocalDateTime date,
    	                            java.lang.reflect.Type type,
    	                            com.google.gson.JsonSerializationContext context) {
    	                        return new com.google.gson.JsonPrimitive(date.toString());
    	                    }
    	                })
    	        .registerTypeAdapter(
    	                java.time.LocalDateTime.class,
    	                new com.google.gson.JsonDeserializer<java.time.LocalDateTime>() {
    	                    @Override
    	                    public java.time.LocalDateTime deserialize(
    	                            com.google.gson.JsonElement json,
    	                            java.lang.reflect.Type type,
    	                            com.google.gson.JsonDeserializationContext context) {
    	                        return java.time.LocalDateTime.parse(json.getAsString());
    	                    }
    	                })
    	        .create();
    }

    // Classe regroupant les profils et les scores
    public static class Donnees {

        private List<ProfilUtilisateur> profils;
        private List<Score> scores;

        public Donnees() {
            this.profils = new ArrayList<>();
            this.scores = new ArrayList<>();
        }

        public List<ProfilUtilisateur> getProfils() {
            return this.profils;
        }

        public List<Score> getScores() {
            return this.scores;
        }
    }

    // Sauvegarder les profils et les scores
    public void sauvegarder(List<ProfilUtilisateur> profils,
                            List<Score> scores) {

        Donnees donnees = new Donnees();

        donnees.profils = profils;
        donnees.scores = scores;

        try (FileWriter writer = new FileWriter(FICHIER)) {

            gson.toJson(donnees, writer);

            System.out.println("Sauvegarde réussie !");

        } catch (IOException e) {

            System.out.println("Erreur lors de la sauvegarde : "
                    + e.getMessage());
        }
    }

    // Charger les données depuis le fichier JSON
    public Donnees charger() {

        try (FileReader reader = new FileReader(FICHIER)) {

            Type type = new TypeToken<Donnees>() {}.getType();

            Donnees donnees = gson.fromJson(reader, type);

            if (donnees != null) {
                return donnees;
            }

        } catch (IOException e) {

            System.out.println("Aucune sauvegarde trouvée.");
        }

        return new Donnees();
    }

}