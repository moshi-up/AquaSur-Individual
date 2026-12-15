package cl.duoc.aquasur.model;

public enum Estado {
    PENDIENTE,
    ENTREGADA;

    @Override
    public String toString() {
        return this == ENTREGADA ? "Entregada" : "Pendiente";
    }
}
