package model;

import java.util.List;

public class ExerciceATrous extends ExerciceCode {

    private final List<String> reponsesAttendues;

    public ExerciceATrous(String id, String enonce, int niveau, String code,
            List<String> reponsesAttendues, String indice, String explication) {
        super(id, enonce, niveau, code, indice, explication);
        this.reponsesAttendues = reponsesAttendues;
    }

    @Override
    public List<String> getReponsesAttendues() {
        return reponsesAttendues;
    }
}
