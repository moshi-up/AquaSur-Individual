package cl.duoc.aquasur.controller;

import cl.duoc.aquasur.model.Cliente;
import cl.duoc.aquasur.repository.AquaSurRepository;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;

import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ClientesController implements ChangeListener<Cliente> {
    @FXML private TableView<Cliente> tablaClientes;
    @FXML private TableColumn<Cliente, String> columnaRut;
    @FXML private TableColumn<Cliente, String> columnaNombres;
    @FXML private TableColumn<Cliente, String> columnaApellidos;
    @FXML private TableColumn<Cliente, String> columnaTelefono;
    @FXML private TableColumn<Cliente, String> columnaCorreo;

    @FXML private TextField campoBusqueda;
    @FXML private TextField campoRut;
    @FXML private TextField campoNombres;
    @FXML private TextField campoApellidos;
    @FXML private TextField campoTelefono;
    @FXML private TextField campoCorreo;
    @FXML private Label tituloFormulario;
    @FXML private Label mensaje;
    @FXML private Button botonGuardar;
    @FXML private Button botonNuevoCliente;
    @FXML private Button botonEliminar;

    private final List<Cliente> clientes = new ArrayList<>();
    private final ObservableList<Cliente> clientesVisibles = FXCollections.observableArrayList();
    private AquaSurRepository repository;

    @FXML
    private void initialize() {
        columnaRut.setCellValueFactory(new PropertyValueFactory<>("rut"));
        columnaNombres.setCellValueFactory(new PropertyValueFactory<>("nombres"));
        columnaApellidos.setCellValueFactory(new PropertyValueFactory<>("apellidos"));
        columnaTelefono.setCellValueFactory(new PropertyValueFactory<>("telefono"));
        columnaCorreo.setCellValueFactory(new PropertyValueFactory<>("correo"));
        tablaClientes.setItems(clientesVisibles);

        tablaClientes.getSelectionModel().selectedItemProperty().addListener(this);
    }

    void configurarRepositorio(AquaSurRepository repository) {
        this.repository = repository;
        try {
            clientes.addAll(repository.listarClientes());
            filtrarClientes();
        } catch (SQLException error) {
            mensaje.setText("No se pudieron cargar los clientes. " + error.getMessage());
        }
    }

    @Override
    public void changed(ObservableValue<? extends Cliente> seleccion, Cliente anterior, Cliente actual) {
        mostrarCliente(actual);
    }

    @FXML
    private void filtrarClientes() {
        String texto = campoBusqueda.getText().trim().toLowerCase(Locale.ROOT);
        List<Cliente> coincidencias = new ArrayList<>();
        for (Cliente cliente : clientes) {
            if (cliente.getRut().toLowerCase(Locale.ROOT).contains(texto)
                    || cliente.getNombres().toLowerCase(Locale.ROOT).contains(texto)
                    || cliente.getApellidos().toLowerCase(Locale.ROOT).contains(texto)) {
                coincidencias.add(cliente);
            }
        }
        Cliente seleccionado = tablaClientes.getSelectionModel().getSelectedItem();
        if (seleccionado != null && !coincidencias.contains(seleccionado)) {
            tablaClientes.getSelectionModel().clearSelection();
        }
        clientesVisibles.setAll(coincidencias);
    }

    private void mostrarCliente(Cliente cliente) {
        boolean editando = cliente != null;
        campoRut.setEditable(!editando);
        botonEliminar.setDisable(!editando);
        tituloFormulario.setText(editando ? "Editar cliente" : "Nuevo cliente");
        if (editando) {
            campoRut.setText(cliente.getRut());
            campoNombres.setText(cliente.getNombres());
            campoApellidos.setText(cliente.getApellidos());
            campoTelefono.setText(cliente.getTelefono());
            campoCorreo.setText(cliente.getCorreo());
        } else {
            campoRut.clear();
            campoNombres.clear();
            campoApellidos.clear();
            campoTelefono.clear();
            campoCorreo.clear();
        }
    }

    @FXML
    private void nuevoCliente() {
        limpiarFormulario();
        mensaje.setText("");
        campoRut.requestFocus();
    }

    private void limpiarFormulario() {
        tablaClientes.getSelectionModel().clearSelection();
        mostrarCliente(null);
    }

    @FXML
    private void guardarCliente() {
        Cliente seleccionado = tablaClientes.getSelectionModel().getSelectedItem();
        try {
            String rut = seleccionado == null ? campoRut.getText() : seleccionado.getRut();
            Cliente cliente = leerFormulario(rut);
            if (seleccionado == null) {
                repository.guardarCliente(cliente);
                clientes.add(cliente);
                mensaje.setText("Cliente registrado.");
            } else if (repository.actualizarCliente(cliente)) {
                clientes.set(clientes.indexOf(seleccionado), cliente);
                mensaje.setText("Cliente actualizado.");
            } else {
                clientes.remove(seleccionado);
                mensaje.setText("El cliente ya no está registrado.");
            }
            limpiarFormulario();
            filtrarClientes();
        } catch (IllegalArgumentException error) {
            mensaje.setText(error.getMessage());
        } catch (SQLException error) {
            if (error.getErrorCode() == 1062) {
                mensaje.setText("Ya existe un cliente con ese RUT.");
            } else {
                mensaje.setText("No se pudo guardar el cliente. " + error.getMessage());
            }
        }
    }

    private Cliente leerFormulario(String rut) {
        String nombres = campoNombres.getText().trim();
        String apellidos = campoApellidos.getText().trim();
        String telefono = campoTelefono.getText().trim();
        String correo = campoCorreo.getText().trim();
        if (rut.isBlank() || nombres.isBlank() || apellidos.isBlank() || telefono.isBlank() || correo.isBlank()) {
            throw new IllegalArgumentException("Completa todos los datos del cliente.");
        }
        if (!correo.matches("[^\\s@]+@[^\\s@]+\\.[^\\s@]+")) {
            throw new IllegalArgumentException("Ingresa un correo válido, por ejemplo ana@ejemplo.cl.");
        }
        if (nombres.length() > 100 || apellidos.length() > 100 || telefono.length() > 20 || correo.length() > 254) {
            throw new IllegalArgumentException("Revisa el largo de los nombres, apellidos, teléfono o correo.");
        }
        return new Cliente(rut, nombres, apellidos, telefono, correo);
    }

    @FXML
    private void eliminarCliente() {
        Cliente cliente = tablaClientes.getSelectionModel().getSelectedItem();
        if (cliente == null) {
            mensaje.setText("Selecciona un cliente para eliminar.");
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION,
                "¿Eliminar a " + cliente + "?", ButtonType.OK, ButtonType.CANCEL);
        confirmacion.initOwner(tablaClientes.getScene().getWindow());
        confirmacion.setHeaderText("Eliminar cliente");
        if (confirmacion.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) {
            return;
        }

        try {
            boolean eliminado = repository.eliminarCliente(cliente.getRut());
            clientes.remove(cliente);
            limpiarFormulario();
            filtrarClientes();
            mensaje.setText(eliminado ? "Cliente eliminado." : "El cliente ya no está registrado.");
        } catch (SQLIntegrityConstraintViolationException error) {
            mensaje.setText("No puedes eliminar un cliente que tiene órdenes asociadas.");
        } catch (SQLException error) {
            mensaje.setText("No se pudo eliminar el cliente. " + error.getMessage());
        }
    }
}
