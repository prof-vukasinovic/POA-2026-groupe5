package sauvegarde;

import com.google.gson.Gson;

public class TestGson {

    public static void main(String[] args) {

        Gson gson = new Gson();

        String pseudo = "Kevin";

        String json = gson.toJson(pseudo);

        System.out.println("JSON généré : " + json);
    }
}
