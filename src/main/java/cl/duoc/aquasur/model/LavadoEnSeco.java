package cl.duoc.aquasur.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public final class LavadoEnSeco extends Orden {

    private CategoriaPrenda categoria;
    private int cantidad;

    public LavadoEnSeco(String codigo, Cliente cliente, Modalidad modalidad,
                        CategoriaPrenda categoria, int cantidad) {
        super(codigo, cliente, modalidad);
        asignarPrendas(categoria, cantidad);
    }

    public LavadoEnSeco(String codigo, Cliente cliente, LocalDate fechaIngreso, Modalidad modalidad,
                        Estado estado, CategoriaPrenda categoria, int cantidad) {
        super(codigo, cliente, fechaIngreso, modalidad, estado);
        asignarPrendas(categoria, cantidad);
    }

    public CategoriaPrenda getCategoria() {
        return categoria;
    }

    public int getCantidad() {
        return cantidad;
    }

    public void setPrendas(CategoriaPrenda categoria, int cantidad) {
        verificarPendiente();
        asignarPrendas(categoria, cantidad);
    }

    private void asignarPrendas(CategoriaPrenda categoria, int cantidad) {
        if (categoria == null) {
            throw new IllegalArgumentException("Selecciona una categoría de prenda.");
        }
        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad de prendas debe ser mayor que cero.");
        }
        this.categoria = categoria;
        this.cantidad = cantidad;
    }

    @Override
    public BigDecimal calcularValorBase() {
        return BigDecimal.valueOf(categoria.getTarifa()).multiply(BigDecimal.valueOf(cantidad));
    }

    @Override
    public String getTipoServicio() {
        return "Lavado en seco";
    }
}