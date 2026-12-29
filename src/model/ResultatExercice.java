package model;

public class ResultatExercice {

    private final String idExercice;
    private final int niveau;
    private final boolean reussi;

    public ResultatExercice(String idExercice, int niveau, boolean reussi) {
        this.idExercice = idExercice;
        this.niveau = niveau;
        this.reussi = reussi;
    }

    public String getIdExercice() {
        return idExercice;
    }

    public int getNiveau() {
        return niveau;
    }

    public boolean isReussi() {
        return reussi;
    }
}
