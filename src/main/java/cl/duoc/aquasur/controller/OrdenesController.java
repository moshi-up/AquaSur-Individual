package cl.duoc.aquasur.controller;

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
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.math.BigDecimal;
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

    private final ObservableList<Orden> ordenes = FXCollections.observableArrayList();

    @FXML
    private void initialize() {
        columnaCodigo.setCellValueFactory(fila ->
                new ReadOnlyStringWrapper(fila.getValue().getCodigo()));
        columnaCliente.setCellValueFactory(fila ->
                new ReadOnlyStringWrapper(fila.getValue().getCliente().getNombres()
                        + " " + fila.getValue().getCliente().getApellidos()));
        columnaFecha.setCellValueFactory(fila ->
                new ReadOnlyObjectWrapper<>(fila.getValue().getFechaIngreso()));
        columnaServicio.setCellValueFactory(fila ->
                new ReadOnlyStringWrapper(fila.getValue().getTipoServicio()));
        columnaModalidad.setCellValueFactory(fila ->
                new ReadOnlyStringWrapper(fila.getValue().getModalidad() == Modalidad.EXPRES
                        ? "Exprés" : "Normal"));
        columnaEstado.setCellValueFactory(fila ->
                new ReadOnlyStringWrapper(fila.getValue().getEstado() == Estado.ENTREGADA
                        ? "Entregada" : "Pendiente"));
        columnaValorFinal.setCellValueFactory(fila ->
                new ReadOnlyObjectWrapper<>(fila.getValue().calcularValorFinal()));
        tablaOrdenes.setItems(ordenes);
    }

    public void cargarOrdenes(List<Orden> nuevasOrdenes) {
        ordenes.setAll(nuevasOrdenes);
    }

    @FXML
    private void abrirFormulario() {
        FXMLLoader cargador = new FXMLLoader(OrdenesController.class.getResource(
                "/cl/duoc/aquasur/view/formulario-orden.fxml"));

        try {
            if (cargador.getLocation() == null) {
                throw new IOException("No se encontró el archivo del formulario.");
            }

            Parent contenido = cargador.load();
            Stage ventana = new Stage();
            ventana.initOwner(tablaOrdenes.getScene().getWindow());
            ventana.initModality(Modality.WINDOW_MODAL);
            ventana.setTitle("Nueva orden");
            ventana.setScene(new Scene(contenido, 480, 480));
            ventana.showAndWait();
        } catch (IOException error) {
            Alert alerta = new Alert(Alert.AlertType.ERROR);
            alerta.initOwner(tablaOrdenes.getScene().getWindow());
            alerta.setHeaderText("No se pudo abrir el formulario.");
            alerta.setContentText(error.getMessage());
            alerta.showAndWait();
        }
    }
}