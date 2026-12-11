package cl.duoc.aquasur.model;

public enum CategoriaPrenda {
    CAMISA(2500),
    PANTALON(3000),
    CHAQUETA(5000),
    ABRIGO(7000);

    private final int tarifa;

    CategoriaPrenda(int tarifa) {
        this.tarifa = tarifa;
    }

    public int getTarifa() {
        return tarifa;
    }
}