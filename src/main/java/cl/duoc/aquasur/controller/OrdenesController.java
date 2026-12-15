package cl.duoc.aquasur.controller;

import cl.duoc.aquasur.dao.ClienteDAO;
import cl.duoc.aquasur.dao.IClienteDAO;
import cl.duoc.aquasur.dao.IOrdenDAO;
import cl.duoc.aquasur.dao.OrdenDAO;
import cl.duoc.aquasur.model.Estado;
import cl.duoc.aquasur.model.Modalidad;
import cl.duoc.aquasur.model.Orden;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class OrdenesController {

    @FXML private TableView<Orden> tablaOrdenes;
    @FXML private TableColumn<Orden, String> columnaCodigo;
    @FXML private TableColumn<Orden, String> columnaCliente;
    @FXML private TableColumn<Orden, LocalDate> columnaFecha;
    @FXML private TableColumn<Orden, String> columnaServicio;
    @FXML private TableColumn<Orden, String> columnaModalidad;
    @FXML private TableColumn<Orden, String> columnaEstado;
    @FXML private TableColumn<Orden, BigDecimal> columnaValorFinal;
    @FXML private Label mensaje;

    private final ObservableList<Orden> ordenes = FXCollections.observableArrayList();
    private final IOrdenDAO ordenDAO = new OrdenDAO();
    private final IClienteDAO clienteDAO = new ClienteDAO();

    @FXML
    private void initialize() {
        columnaCodigo.setCellValueFactory(new PropertyValueFactory<>("codigo"));
        columnaCliente.setCellValueFactory(fila ->
                new ReadOnlyStringWrapper(fila.getValue().getCliente().getNombres()
                        + " " + fila.getValue().getCliente().getApellidos()));
        columnaFecha.setCellValueFactory(new PropertyValueFactory<>("fechaIngreso"));
        columnaServicio.setCellValueFactory(new PropertyValueFactory<>("tipoServicio"));
        columnaModalidad.setCellValueFactory(fila ->
                new ReadOnlyStringWrapper(fila.getValue().getModalidad() == Modalidad.EXPRES
                        ? "Exprés" : "Normal"));
        columnaEstado.setCellValueFactory(fila ->
                new ReadOnlyStringWrapper(fila.getValue().getEstado() == Estado.ENTREGADA
                        ? "Entregada" : "Pendiente"));
        columnaValorFinal.setCellValueFactory(fila ->
                new ReadOnlyObjectWrapper<>(fila.getValue().calcularValorFinal()));
        tablaOrdenes.setItems(ordenes);
        recargarOrdenes();
    }

    public void cargarOrdenes(List<Orden> nuevasOrdenes) {
        ordenes.setAll(nuevasOrdenes);
    }

    private void recargarOrdenes() {
        try {
            cargarOrdenes(ordenDAO.listarTodos());
            mensaje.setText("");
        } catch (SQLException error) {
            mensaje.setText("No se pudieron cargar las órdenes. " + error.getMessage());
        }
    }

    @FXML
    private void abrirFormulario() {
        try {
            FXMLLoader cargador = cargarVista("formulario-orden.fxml");
            Parent contenido = cargador.load();
            FormularioOrdenController formulario = cargador.getController();
            formulario.cargarClientes(clienteDAO.listarTodos());
            mostrarVentana(contenido, "Nueva orden", 480, 560);

            Orden guardada = formulario.getOrdenGuardada();
            if (guardada != null) {
                ordenes.add(guardada);
                mensaje.setText("Orden " + guardada.getCodigo() + " registrada.");
            }
        } catch (SQLException error) {
            mensaje.setText("No se pudieron cargar los clientes. " + error.getMessage());
        } catch (IOException error) {
            mostrarError("Nueva orden", error);
        }
    }

    @FXML
    private void abrirClientes() {
        try {
            Parent contenido = cargarVista("vista-clientes.fxml").load();
            mostrarVentana(contenido, "Clientes", 820, 560);
            recargarOrdenes();
        } catch (IOException error) {
            mostrarError("Clientes", error);
        }
    }

    private FXMLLoader cargarVista(String archivo) throws IOException {
        FXMLLoader cargador = new FXMLLoader(OrdenesController.class.getResource(
                "/cl/duoc/aquasur/view/" + archivo));
        if (cargador.getLocation() == null) {
            throw new IOException("No se encontró " + archivo + ".");
        }
        return cargador;
    }

    private void mostrarVentana(Parent contenido, String titulo, double ancho, double alto) {
        Stage ventana = new Stage();
        ventana.initOwner(tablaOrdenes.getScene().getWindow());
        ventana.initModality(Modality.WINDOW_MODAL);
        ventana.setTitle(titulo);
        ventana.setScene(new Scene(contenido, ancho, alto));
        ventana.showAndWait();
    }

    private void mostrarError(String titulo, IOException error) {
        Alert alerta = new Alert(Alert.AlertType.ERROR);
        alerta.initOwner(tablaOrdenes.getScene().getWindow());
        alerta.setHeaderText("No se pudo abrir " + titulo + ".");
        alerta.setContentText(error.getMessage());
        alerta.showAndWait();
    }
}
