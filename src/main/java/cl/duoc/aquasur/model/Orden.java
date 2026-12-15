package cl.duoc.aquasur.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

public abstract class Orden implements ICalculable {

    private static final BigDecimal MONTO_MINIMO_DESCUENTO = BigDecimal.valueOf(30000);
    private static final BigDecimal TASA_DESCUENTO = new BigDecimal("0.10");
    private static final BigDecimal TASA_RECARGO_EXPRES = new BigDecimal("0.20");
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

    public String getNombreCliente() {
        return cliente.getNombres() + " " + cliente.getApellidos();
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
    public final BigDecimal calcularDescuento() {
        return calcularDescuento(calcularValorBase());
    }

    public final BigDecimal calcularRecargo() {
        return calcularRecargo(calcularSubtotal());
    }

    public final BigDecimal calcularValorFinal() {
        BigDecimal subtotal = calcularSubtotal();
        return subtotal.add(calcularRecargo(subtotal)).setScale(0, RoundingMode.HALF_UP);
    }

    public BigDecimal getValorFinal() {
        return calcularValorFinal();
    }

    private BigDecimal calcularSubtotal() {
        BigDecimal base = calcularValorBase();
        return base.subtract(calcularDescuento(base));
    }

    private BigDecimal calcularDescuento(BigDecimal base) {
        if (base.compareTo(MONTO_MINIMO_DESCUENTO) >= 0) {
            return base.multiply(TASA_DESCUENTO);
        }
        return BigDecimal.ZERO;
    }

    private BigDecimal calcularRecargo(BigDecimal subtotal) {
        if (modalidad == Modalidad.EXPRES) {
            return subtotal.multiply(TASA_RECARGO_EXPRES);
        }
        return BigDecimal.ZERO;
    }
}
