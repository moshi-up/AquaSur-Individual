package cl.duoc.aquasur.controller;

import cl.duoc.aquasur.model.CategoriaPrenda;
import cl.duoc.aquasur.model.Cliente;
import cl.duoc.aquasur.model.LavadoEnSeco;
import cl.duoc.aquasur.model.LavadoPorPeso;
import cl.duoc.aquasur.model.Modalidad;
import cl.duoc.aquasur.model.Orden;
import cl.duoc.aquasur.repository.AquaSurRepository;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.text.NumberFormat;
import java.util.Locale;

public class FormularioOrdenController {

    private static final String LAVADO_POR_PESO = "Lavado por peso";
    private static final String LAVADO_EN_SECO = "Lavado en seco";
    private static final String CODIGO_PREVIA = "VISTA-PREVIA";

    @FXML private ComboBox<Cliente> comboCliente;
    @FXML private ComboBox<String> comboServicio;
    @FXML private ComboBox<Modalidad> comboModalidad;
    @FXML private ComboBox<CategoriaPrenda> comboCategoria;
    @FXML private TextField campoCodigo;
    @FXML private TextField campoPeso;
    @FXML private TextField campoCantidad;
    @FXML private VBox camposPeso;
    @FXML private VBox camposSeco;
    @FXML private Label tituloFormulario;
    @FXML private Label valorBase;
    @FXML private Label descuento;
    @FXML private Label recargo;
    @FXML private Label valorFinal;
    @FXML private Label mensaje;
    @FXML private Button botonGuardar;
    @FXML private Button botonCancelar;

    private final NumberFormat formatoPesos = NumberFormat.getNumberInstance(Locale.forLanguageTag("es-CL"));
    private AquaSurRepository repository;
    private Orden ordenEnEdicion;
    private Orden ordenGuardada;

    @FXML
    private void initialize() {
        comboServicio.getItems().setAll(LAVADO_POR_PESO, LAVADO_EN_SECO);
        comboModalidad.getItems().setAll(Modalidad.values());
        comboCategoria.getItems().setAll(CategoriaPrenda.values());
        comboModalidad.setValue(Modalidad.NORMAL);

        cambiarTipoServicio();
    }

    void configurarRepositorio(AquaSurRepository repository) throws SQLException {
        this.repository = repository;
        comboCliente.getItems().setAll(repository.listarClientes());
        actualizarCobro();
    }

    void cargarEdicion(Orden orden) {
        orden.verificarPendiente();
        ordenEnEdicion = orden;
        tituloFormulario.setText("Editar orden");
        campoCodigo.setText(orden.getCodigo());
        campoCodigo.setEditable(false);
        comboServicio.setValue(orden.getTipoServicio());
        comboServicio.setDisable(true);
        comboModalidad.setValue(orden.getModalidad());

        for (Cliente cliente : comboCliente.getItems()) {
            if (cliente.getRut().equals(orden.getCliente().getRut())) {
                comboCliente.setValue(cliente);
                break;
            }
        }

        if (orden instanceof LavadoPorPeso lavado) {
            campoPeso.setText(lavado.getPesoKg().stripTrailingZeros().toPlainString().replace('.', ','));
        } else if (orden instanceof LavadoEnSeco lavado) {
            comboCategoria.setValue(lavado.getCategoria());
            campoCantidad.setText(Integer.toString(lavado.getCantidad()));
        }
        cambiarTipoServicio();
    }

    Orden getOrdenGuardada() {
        return ordenGuardada;
    }

    @FXML
    private void cambiarTipoServicio() {
        mostrarCampos(comboServicio.getValue());
        actualizarCobro();
    }

    private void mostrarCampos(String servicio) {
        boolean porPeso = LAVADO_POR_PESO.equals(servicio);
        boolean enSeco = LAVADO_EN_SECO.equals(servicio);

        camposPeso.setVisible(porPeso);
        camposPeso.setManaged(porPeso);
        camposSeco.setVisible(enSeco);
        camposSeco.setManaged(enSeco);
    }

    @FXML
    private void actualizarCobro() {
        try {
            Orden orden = crearOrden(CODIGO_PREVIA);
            valorBase.setText(mostrarPesos(orden.calcularValorBase()));
            descuento.setText(mostrarPesos(orden.calcularDescuento()));
            recargo.setText(mostrarPesos(orden.calcularRecargo()));
            valorFinal.setText(mostrarPesos(orden.calcularValorFinal()));
        } catch (IllegalArgumentException error) {
            valorBase.setText("—");
            descuento.setText("—");
            recargo.setText("—");
            valorFinal.setText("—");
            mensaje.setText(error.getMessage());
            botonGuardar.setDisable(true);
            return;
        }

        String codigo = campoCodigo.getText().trim();
        boolean codigoValido = !codigo.isEmpty() && codigo.length() <= 40;
        botonGuardar.setDisable(!codigoValido);
        mensaje.setText(codigoValido ? "" : "Ingresa un código de hasta 40 caracteres.");
    }

    private Orden crearOrden(String codigo) {
        Cliente cliente = comboCliente.getValue();
        String servicio = ordenEnEdicion == null ? comboServicio.getValue() : ordenEnEdicion.getTipoServicio();
        Modalidad modalidad = comboModalidad.getValue();

        if (comboCliente.getItems().isEmpty()) {
            throw new IllegalArgumentException("Registra un cliente antes de guardar una orden.");
        }
        if (cliente == null || servicio == null || modalidad == null) {
            throw new IllegalArgumentException("Selecciona el cliente, el tipo de servicio y la modalidad.");
        }

        if (LAVADO_POR_PESO.equals(servicio)) {
            String peso = campoPeso.getText().trim();
            if (!peso.matches("[0-9]+([.,][0-9]+)?")) {
                throw new IllegalArgumentException("Ingresa un peso válido, por ejemplo 4,5 kg.");
            }
            BigDecimal kilos = new BigDecimal(peso.replace(',', '.'));
            if (ordenEnEdicion != null) {
                return new LavadoPorPeso(codigo, cliente, ordenEnEdicion.getFechaIngreso(),
                        modalidad, ordenEnEdicion.getEstado(), kilos);
            }
            return new LavadoPorPeso(codigo, cliente, modalidad, kilos);
        }

        CategoriaPrenda categoria = comboCategoria.getValue();
        String cantidad = campoCantidad.getText().trim();
        if (categoria == null || !cantidad.matches("[0-9]+")) {
            throw new IllegalArgumentException("Selecciona una categoría e ingresa una cantidad entera positiva.");
        }
        try {
            int prendas = Integer.parseInt(cantidad);
            if (ordenEnEdicion != null) {
                return new LavadoEnSeco(codigo, cliente, ordenEnEdicion.getFechaIngreso(),
                        modalidad, ordenEnEdicion.getEstado(), categoria, prendas);
            }
            return new LavadoEnSeco(codigo, cliente, modalidad, categoria, prendas);
        } catch (NumberFormatException error) {
            throw new IllegalArgumentException("Ingresa una cantidad que quepa en un número entero.");
        }
    }

    private String mostrarPesos(BigDecimal monto) {
        formatoPesos.setMaximumFractionDigits(Math.max(0, monto.stripTrailingZeros().scale()));
        return "$" + formatoPesos.format(monto);
    }
    @FXML
    private void guardar() {
        String codigo = ordenEnEdicion == null ? campoCodigo.getText().trim() : ordenEnEdicion.getCodigo();
        if (codigo.isEmpty() || codigo.length() > 40) {
            mensaje.setText("Ingresa un código de hasta 40 caracteres.");
            return;
        }

        try {
            Orden orden = crearOrden(codigo);
            if (ordenEnEdicion == null) {
                repository.guardarOrden(orden);
            } else if (!repository.actualizarOrden(orden)) {
                mensaje.setText("La orden ya no está disponible para editar.");
                return;
            }
            ordenGuardada = orden;
            cerrarFormulario();
        } catch (IllegalArgumentException | IllegalStateException error) {
            mensaje.setText(error.getMessage());
        } catch (SQLException error) {
            if (error.getErrorCode() == 1062) {
                mensaje.setText("Ya existe una orden con ese código.");
            } else {
                mensaje.setText("No se pudo guardar la orden. " + error.getMessage());
            }
        }
    }

    @FXML
    private void cerrarFormulario() {
        botonCancelar.getScene().getWindow().hide();
    }
}
