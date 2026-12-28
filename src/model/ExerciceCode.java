package model;

import java.util.List;

public abstract class ExerciceCode extends Exercice {

    private final String code;
    private final String indice;
    private final String explication;

    protected ExerciceCode(String id, String enonce, int niveau,
            String code, String indice, String explication) {
        super(id, enonce, niveau);
        this.code = code;
        this.indice = indice;
        this.explication = explication;
    }

    public String getCode() {
        return code;
    }

    public String getIndice() {
        return indice;
    }

    public String getExplication() {
        return explication;
    }

    public abstract List<String> getReponsesAttendues();
}