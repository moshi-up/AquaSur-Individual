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
}