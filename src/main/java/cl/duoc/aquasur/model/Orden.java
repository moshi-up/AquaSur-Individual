package cl.duoc.aquasur.model;

import java.time.LocalDate;

public abstract class Orden implements ICalculable {

    private final String codigo;
    private final LocalDate fechaIngreso;
    private Cliente cliente;
    private Modalidad modalidad;
    private Estado estado;

    protected Orden(String codigo, Cliente cliente, Modalidad modalidad) {
        this(codigo, cliente, LocalDate.now(), modalidad, Estado.PENDIENTE);
    }

    // Recupera una orden con la fecha y el estado que ya tenía guardados.
    protected Orden(String codigo, Cliente cliente, LocalDate fechaIngreso,
                    Modalidad modalidad, Estado estado) {
        if (codigo == null || codigo.isBlank()) {
            throw new IllegalArgumentException("El código de la orden es obligatorio.");
        }
        if (cliente == null || fechaIngreso == null || modalidad == null || estado == null) {
            throw new IllegalArgumentException("La orden requiere cliente, fecha, modalidad y estado.");
        }

        this.codigo = codigo;
        this.cliente = cliente;
        this.fechaIngreso = fechaIngreso;
        this.modalidad = modalidad;
        this.estado = estado;
    }

    public String getCodigo() {
        return codigo;
    }

    public LocalDate getFechaIngreso() {
        return fechaIngreso;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public Modalidad getModalidad() {
        return modalidad;
    }

    public Estado getEstado() {
        return estado;
    }

    public abstract String getTipoServicio();

    public void setCliente(Cliente cliente) {
        verificarPendiente();
        if (cliente == null) {
            throw new IllegalArgumentException("Selecciona un cliente para la orden.");
        }
        this.cliente = cliente;
    }

    public void setModalidad(Modalidad modalidad) {
        verificarPendiente();
        if (modalidad == null) {
            throw new IllegalArgumentException("Selecciona la modalidad de la orden.");
        }
        this.modalidad = modalidad;
    }

    public final void marcarEntregada() {
        verificarPendiente();
        estado = Estado.ENTREGADA;
    }

    public final void verificarPendiente() {
        if (estado != Estado.PENDIENTE) {
            throw new IllegalStateException("Una orden entregada solo se puede consultar.");
        }
    }
}