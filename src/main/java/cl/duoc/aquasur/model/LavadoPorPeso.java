package cl.duoc.aquasur.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public final class LavadoPorPeso extends Orden {

    private static final BigDecimal TARIFA_POR_KILO = BigDecimal.valueOf(3500);

    private BigDecimal pesoKg;

    public LavadoPorPeso(String codigo, Cliente cliente, Modalidad modalidad, BigDecimal pesoKg) {
        super(codigo, cliente, modalidad);
        asignarPeso(pesoKg);
    }

    public LavadoPorPeso(String codigo, Cliente cliente, LocalDate fechaIngreso,
                         Modalidad modalidad, Estado estado, BigDecimal pesoKg) {
        super(codigo, cliente, fechaIngreso, modalidad, estado);
        asignarPeso(pesoKg);
    }

    public BigDecimal getPesoKg() {
        return pesoKg;
    }

    public void setPesoKg(BigDecimal pesoKg) {
        verificarPendiente();
        asignarPeso(pesoKg);
    }

    private void asignarPeso(BigDecimal pesoKg) {
        if (pesoKg == null || pesoKg.compareTo(BigDecimal.ONE) < 0) {
            throw new IllegalArgumentException("El peso debe ser de al menos 1 kg.");
        }
        if (pesoKg.stripTrailingZeros().scale() > 3 || pesoKg.compareTo(BigDecimal.valueOf(1_000_000_000L)) >= 0) {
            throw new IllegalArgumentException("Ingresa un peso con hasta 9 dígitos enteros y 3 decimales.");
        }
        this.pesoKg = pesoKg;
    }

    @Override
    public BigDecimal calcularValorBase() {
        return pesoKg.multiply(TARIFA_POR_KILO);
    }

    @Override
    public String getTipoServicio() {
        return "Lavado por peso";
    }
}
