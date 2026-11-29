package apprentissage.exercices;

public abstract class Exercice {

    private final String id;
    private final String enonce;
    private final int niveau;

    public Exercice(String id, String enonce, int niveau) {
        this.id = id;
        this.enonce = enonce;
        this.niveau = niveau;
    }

    public String getId() {
        return id;
    }

    public String getEnonce() {
        return enonce;
    }

    public int getNiveau() {
        return niveau;
    }
}