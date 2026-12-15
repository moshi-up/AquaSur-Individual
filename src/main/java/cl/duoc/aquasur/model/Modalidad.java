package cl.duoc.aquasur.model;

public enum Modalidad {
    NORMAL,
    EXPRES;

    @Override
    public String toString() {
        return this == EXPRES ? "Exprés" : "Normal";
    }
}
