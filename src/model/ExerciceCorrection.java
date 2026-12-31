package model;

import java.util.List;

public class ExerciceCorrection extends ExerciceCode {

    private final String codeCorrige;

    public ExerciceCorrection(String id, String enonce, int niveau, String codeErrone,
            String codeCorrige, String indice, String explication) {
        super(id, enonce, niveau, codeErrone, indice, explication);
        this.codeCorrige = codeCorrige;
    }

    @Override
    public List<String> getReponsesAttendues() {
        return List.of(codeCorrige);
    }
}