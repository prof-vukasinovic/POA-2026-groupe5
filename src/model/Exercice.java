package model;

public abstract class Exercice {

    private final String id;
    private final String enonce;
    private final int niveau;

    protected Exercice(String id, String enonce, int niveau) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Un exercice doit avoir un id.");
        }
        if (enonce == null || enonce.isBlank()) {
            throw new IllegalArgumentException("Énoncé vide pour l'exercice " + id + ".");
        }
        if (niveau < 1) {
            throw new IllegalArgumentException("Niveau incorrect pour l'exercice " + id + ".");
        }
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

    /** Numéro du niveau, égal à Niveau.getId(). */
    public int getNiveau() {
        return niveau;
    }
}
