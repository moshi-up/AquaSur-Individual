package cl.duoc.aquasur.controller;

import cl.duoc.aquasur.dao.IOrdenDAO;
import cl.duoc.aquasur.dao.OrdenDAO;
import cl.duoc.aquasur.model.CategoriaPrenda;
import cl.duoc.aquasur.model.Cliente;
import cl.duoc.aquasur.model.LavadoEnSeco;
import cl.duoc.aquasur.model.LavadoPorPeso;
import cl.duoc.aquasur.model.Modalidad;
import cl.duoc.aquasur.model.Orden;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.text.NumberFormat;
import java.util.List;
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
    @FXML private Label valorBase;
    @FXML private Label descuento;
    @FXML private Label recargo;
    @FXML private Label valorFinal;
    @FXML private Label mensaje;
    @FXML private Button botonGuardar;

    private final NumberFormat formatoPesos = NumberFormat.getNumberInstance(Locale.forLanguageTag("es-CL"));
    private final IOrdenDAO ordenDAO = new OrdenDAO();
    private Orden ordenGuardada;

    @FXML
    private void initialize() {
        comboServicio.getItems().setAll(LAVADO_POR_PESO, LAVADO_EN_SECO);
        comboModalidad.getItems().setAll(Modalidad.values());
        comboCategoria.getItems().setAll(CategoriaPrenda.values());
        comboModalidad.setValue(Modalidad.NORMAL);

        campoCodigo.textProperty().addListener((observable, anterior, actual) -> actualizarCobro());
        campoPeso.textProperty().addListener((observable, anterior, actual) -> actualizarCobro());
        campoCantidad.textProperty().addListener((observable, anterior, actual) -> actualizarCobro());

        cambiarTipoServicio();
    }

    public void cargarClientes(List<Cliente> clientes) {
        comboCliente.getItems().setAll(clientes);
        actualizarCobro();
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
        String servicio = comboServicio.getValue();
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
            return new LavadoPorPeso(codigo, cliente, modalidad, new BigDecimal(peso.replace(',', '.')));
        }

        CategoriaPrenda categoria = comboCategoria.getValue();
        String cantidad = campoCantidad.getText().trim();
        if (categoria == null || !cantidad.matches("[0-9]+")) {
            throw new IllegalArgumentException("Selecciona una categoría e ingresa una cantidad entera positiva.");
        }
        try {
            return new LavadoEnSeco(codigo, cliente, modalidad, categoria, Integer.parseInt(cantidad));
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
        String codigo = campoCodigo.getText().trim();
        if (codigo.isEmpty() || codigo.length() > 40) {
            mensaje.setText("Ingresa un código de hasta 40 caracteres.");
            return;
        }

        try {
            Orden orden = crearOrden(codigo);
            ordenDAO.guardar(orden);
            ordenGuardada = orden;
            cerrarFormulario();
        } catch (IllegalArgumentException error) {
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
        botonGuardar.getScene().getWindow().hide();
    }
}
