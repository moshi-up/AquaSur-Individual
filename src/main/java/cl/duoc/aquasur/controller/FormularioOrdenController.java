package cl.duoc.aquasur.controller;

import cl.duoc.aquasur.model.CategoriaPrenda;
import cl.duoc.aquasur.model.Cliente;
import cl.duoc.aquasur.model.LavadoEnSeco;
import cl.duoc.aquasur.model.LavadoPorPeso;
import cl.duoc.aquasur.model.Modalidad;
import cl.duoc.aquasur.model.Orden;
import javafx.beans.InvalidationListener;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;
import javafx.scene.control.Button;

import java.math.BigDecimal;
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
    @FXML private TextField campoPeso;
    @FXML private TextField campoCantidad;
    @FXML private VBox camposPeso;
    @FXML private VBox camposSeco;
    @FXML private Label valorBase;
    @FXML private Label descuento;
    @FXML private Label recargo;
    @FXML private Label valorFinal;
    @FXML private Button botonCancelar;

    private final NumberFormat formatoPesos = NumberFormat.getNumberInstance(Locale.forLanguageTag("es-CL"));

    @FXML
    private void initialize() {
        comboServicio.getItems().setAll(LAVADO_POR_PESO, LAVADO_EN_SECO);
        comboModalidad.getItems().setAll(Modalidad.values());
        comboCategoria.getItems().setAll(CategoriaPrenda.values());
        comboModalidad.setValue(Modalidad.NORMAL);

        // El selector muestra los datos del cliente y conserva el objeto Cliente.
        comboCliente.setConverter(new StringConverter<Cliente>() {
            @Override
            public String toString(Cliente cliente) {
                if (cliente == null) {
                    return "";
                }
                return cliente.getNombres() + " " + cliente.getApellidos() + " (" + cliente.getRut() + ")";
            }

            @Override
            public Cliente fromString(String texto) {
                return null;
            }
        });

        comboServicio.valueProperty().addListener((observable, anterior, servicio) -> {
            mostrarCampos(servicio);
            actualizarCobro();
        });

        InvalidationListener recalcular = observable -> actualizarCobro();
        comboCliente.valueProperty().addListener(recalcular);
        comboModalidad.valueProperty().addListener(recalcular);
        comboCategoria.valueProperty().addListener(recalcular);
        campoPeso.textProperty().addListener(recalcular);
        campoCantidad.textProperty().addListener(recalcular);

        mostrarCampos(comboServicio.getValue());
    }

    public void cargarClientes(List<Cliente> clientes) {
        comboCliente.getItems().setAll(clientes);
    }

    private void mostrarCampos(String servicio) {
        boolean porPeso = LAVADO_POR_PESO.equals(servicio);
        boolean enSeco = LAVADO_EN_SECO.equals(servicio);

        camposPeso.setVisible(porPeso);
        camposPeso.setManaged(porPeso);
        camposSeco.setVisible(enSeco);
        camposSeco.setManaged(enSeco);
    }

    private void actualizarCobro() {
        Orden orden = crearVistaPrevia();
        if (orden == null) {
            valorBase.setText("—");
            descuento.setText("—");
            recargo.setText("—");
            valorFinal.setText("—");
            return;
        }

        valorBase.setText(mostrarPesos(orden.calcularValorBase()));
        descuento.setText(mostrarPesos(orden.calcularDescuento()));
        recargo.setText(mostrarPesos(orden.calcularRecargo()));
        valorFinal.setText(mostrarPesos(orden.calcularValorFinal()));
    }

    private Orden crearVistaPrevia() {
        Cliente cliente = comboCliente.getValue();
        String servicio = comboServicio.getValue();
        Modalidad modalidad = comboModalidad.getValue();

        if (cliente == null || servicio == null || modalidad == null) {
            return null;
        }

        try {
            if (LAVADO_POR_PESO.equals(servicio)) {
                String peso = campoPeso.getText().trim();
                if (peso.matches("[0-9]+([.,][0-9]+)?")) {
                    return new LavadoPorPeso(CODIGO_PREVIA, cliente, modalidad,
                            new BigDecimal(peso.replace(',', '.')));
                }
            } else if (LAVADO_EN_SECO.equals(servicio)) {
                CategoriaPrenda categoria = comboCategoria.getValue();
                String cantidad = campoCantidad.getText().trim();
                if (categoria != null && cantidad.matches("[0-9]+")) {
                    return new LavadoEnSeco(CODIGO_PREVIA, cliente, modalidad,
                            categoria, Integer.parseInt(cantidad));
                }
            }
        } catch (IllegalArgumentException entradaInvalida) {
            return null;
        }

        return null;
    }

    private String mostrarPesos(BigDecimal monto) {
        formatoPesos.setMaximumFractionDigits(Math.max(0, monto.stripTrailingZeros().scale()));
        return "$" + formatoPesos.format(monto);
    }
    @FXML
    private void cancelar() {
        botonCancelar.getScene().getWindow().hide();
    }
}