package cl.duoc.aquasur.controller;

import cl.duoc.aquasur.model.Estado;
import cl.duoc.aquasur.model.LavadoEnSeco;
import cl.duoc.aquasur.model.LavadoPorPeso;
import cl.duoc.aquasur.model.Modalidad;
import cl.duoc.aquasur.model.Orden;
import cl.duoc.aquasur.repository.AquaSurRepository;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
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
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class OrdenesController implements ChangeListener<Orden> {

    private static final String TODOS = "Todos";

    @FXML private TableView<Orden> tablaOrdenes;
    @FXML private TableColumn<Orden, String> columnaCodigo;
    @FXML private TableColumn<Orden, String> columnaCliente;
    @FXML private TableColumn<Orden, LocalDate> columnaFecha;
    @FXML private TableColumn<Orden, String> columnaServicio;
    @FXML private TableColumn<Orden, Modalidad> columnaModalidad;
    @FXML private TableColumn<Orden, Estado> columnaEstado;
    @FXML private TableColumn<Orden, BigDecimal> columnaValorFinal;
    @FXML private TextField campoBusqueda;
    @FXML private ComboBox<String> filtroEstado;
    @FXML private Label cantidadVisible;
    @FXML private Label totalVisible;
    @FXML private Label mensaje;
    @FXML private Button botonNuevaOrden;
    @FXML private Button botonClientes;
    @FXML private Button botonDetalle;
    @FXML private Button botonEditar;
    @FXML private Button botonEliminar;
    @FXML private Button botonEntregar;

    private final List<Orden> ordenes = new ArrayList<>();
    private final ObservableList<Orden> ordenesVisibles = FXCollections.observableArrayList();
    private AquaSurRepository repository;

    @FXML
    private void initialize() {
        columnaCodigo.setCellValueFactory(new PropertyValueFactory<>("codigo"));
        columnaCliente.setCellValueFactory(new PropertyValueFactory<>("nombreCliente"));
        columnaFecha.setCellValueFactory(new PropertyValueFactory<>("fechaIngreso"));
        columnaServicio.setCellValueFactory(new PropertyValueFactory<>("tipoServicio"));
        columnaModalidad.setCellValueFactory(new PropertyValueFactory<>("modalidad"));
        columnaEstado.setCellValueFactory(new PropertyValueFactory<>("estado"));
        columnaValorFinal.setCellValueFactory(new PropertyValueFactory<>("valorFinal"));
        tablaOrdenes.setItems(ordenesVisibles);
        tablaOrdenes.getSelectionModel().selectedItemProperty().addListener(this);
        filtroEstado.getItems().setAll(TODOS, Estado.PENDIENTE.toString(), Estado.ENTREGADA.toString());
        filtroEstado.setValue(TODOS);
        actualizarAcciones();
    }

    public void configurarRepositorio(AquaSurRepository repository) {
        this.repository = repository;
        recargarOrdenes();
    }

    @Override
    public void changed(ObservableValue<? extends Orden> seleccion, Orden anterior, Orden actual) {
        actualizarAcciones();
    }

    public void cargarOrdenes(List<Orden> nuevasOrdenes) {
        ordenes.clear();
        ordenes.addAll(nuevasOrdenes);
        filtrarOrdenes();
    }

    @FXML
    private void filtrarOrdenes() {
        String texto = campoBusqueda.getText().trim().toLowerCase(Locale.ROOT);
        String estado = filtroEstado.getValue();
        List<Orden> coincidencias = new ArrayList<>();
        BigDecimal total = BigDecimal.ZERO;

        for (Orden orden : ordenes) {
            boolean coincideTexto = orden.getCodigo().toLowerCase(Locale.ROOT).contains(texto)
                    || orden.getNombreCliente().toLowerCase(Locale.ROOT).contains(texto);
            boolean coincideEstado = estado == null || TODOS.equals(estado) || estado.equals(orden.getEstado().toString());
            if (coincideTexto && coincideEstado) {
                coincidencias.add(orden);
                total = total.add(orden.calcularValorFinal());
            }
        }

        Orden seleccionada = tablaOrdenes.getSelectionModel().getSelectedItem();
        ordenesVisibles.setAll(coincidencias);
        if (seleccionada != null && coincidencias.contains(seleccionada)) {
            tablaOrdenes.getSelectionModel().select(seleccionada);
        } else {
            tablaOrdenes.getSelectionModel().clearSelection();
        }
        cantidadVisible.setText("Órdenes visibles: " + coincidencias.size());
        totalVisible.setText("Total visible: " + monto(total));
        actualizarAcciones();
    }

    private void recargarOrdenes() {
        try {
            cargarOrdenes(repository.listarOrdenes());
            mensaje.setText("");
        } catch (SQLException error) {
            mensaje.setText("No se pudieron cargar las órdenes. " + error.getMessage());
        }
    }

    @FXML
    private void abrirFormulario() {
        mostrarFormulario(null);
    }

    @FXML
    private void editarOrden() {
        Orden seleccionada = tablaOrdenes.getSelectionModel().getSelectedItem();
        if (seleccionada != null) {
            mostrarFormulario(seleccionada);
        }
    }

    private void mostrarFormulario(Orden seleccionada) {
        String titulo = seleccionada == null ? "Nueva orden" : "Editar orden";
        try {
            FXMLLoader cargador = cargarVista("formulario-orden.fxml");
            Parent contenido = cargador.load();
            FormularioOrdenController formulario = cargador.getController();
            formulario.configurarRepositorio(repository);
            if (seleccionada != null) {
                formulario.cargarEdicion(seleccionada);
            }
            mostrarVentana(contenido, titulo, 480, 560);

            Orden guardada = formulario.getOrdenGuardada();
            if (guardada != null) {
                if (seleccionada == null) {
                    ordenes.add(guardada);
                    mensaje.setText("Orden " + guardada.getCodigo() + " registrada.");
                } else {
                    ordenes.set(ordenes.indexOf(seleccionada), guardada);
                    mensaje.setText("Orden " + guardada.getCodigo() + " actualizada.");
                }
                filtrarOrdenes();
                if (ordenesVisibles.contains(guardada)) {
                    tablaOrdenes.getSelectionModel().select(guardada);
                }
            }
        } catch (IllegalStateException error) {
            mensaje.setText(error.getMessage());
        } catch (SQLException error) {
            mensaje.setText("No se pudieron cargar los clientes. " + error.getMessage());
        } catch (IOException error) {
            mostrarError(titulo, error);
        }
    }

    private void actualizarAcciones() {
        Orden seleccionada = tablaOrdenes.getSelectionModel().getSelectedItem();
        boolean pendiente = seleccionada != null && seleccionada.getEstado() == Estado.PENDIENTE;
        botonDetalle.setDisable(seleccionada == null);
        botonEditar.setDisable(!pendiente);
        botonEliminar.setDisable(!pendiente);
        botonEntregar.setDisable(!pendiente);
    }

    @FXML
    private void mostrarDetalle() {
        Orden seleccionada = tablaOrdenes.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            return;
        }

        String servicio;
        if (seleccionada instanceof LavadoPorPeso lavado) {
            servicio = "Peso: " + lavado.getPesoKg().stripTrailingZeros().toPlainString() + " kg";
        } else if (seleccionada instanceof LavadoEnSeco lavado) {
            servicio = "Categoría: " + lavado.getCategoria() + "\nCantidad: " + lavado.getCantidad();
        } else {
            servicio = seleccionada.getTipoServicio();
        }

        Alert detalle = new Alert(Alert.AlertType.INFORMATION);
        detalle.initOwner(tablaOrdenes.getScene().getWindow());
        detalle.setTitle("Detalle de la orden");
        detalle.setHeaderText("Orden " + seleccionada.getCodigo());
        detalle.setContentText("Cliente: " + seleccionada.getCliente()
                + "\nFecha: " + seleccionada.getFechaIngreso()
                + "\nServicio: " + seleccionada.getTipoServicio()
                + "\nModalidad: " + seleccionada.getModalidad()
                + "\nEstado: " + seleccionada.getEstado() + "\n" + servicio
                + "\n\nValor base: " + monto(seleccionada.calcularValorBase())
                + "\nDescuento: " + monto(seleccionada.calcularDescuento())
                + "\nRecargo: " + monto(seleccionada.calcularRecargo())
                + "\nValor final: " + monto(seleccionada.calcularValorFinal()));
        detalle.getDialogPane().setPrefWidth(420);
        detalle.showAndWait();
    }

    private String monto(BigDecimal valor) {
        return "$" + valor.stripTrailingZeros().toPlainString();
    }

    @FXML
    private void eliminarOrden() {
        Orden seleccionada = tablaOrdenes.getSelectionModel().getSelectedItem();
        if (seleccionada == null || !confirmar("Eliminar orden", "¿Eliminar la orden " + seleccionada.getCodigo() + "?")) {
            return;
        }

        try {
            if (repository.eliminarOrden(seleccionada)) {
                ordenes.remove(seleccionada);
                filtrarOrdenes();
                mensaje.setText("Orden eliminada.");
            } else {
                recargarOrdenes();
                mensaje.setText("La orden ya no está disponible para eliminar.");
            }
        } catch (IllegalStateException error) {
            mensaje.setText(error.getMessage());
        } catch (SQLException error) {
            mensaje.setText("No se pudo eliminar la orden. " + error.getMessage());
        }
    }

    @FXML
    private void entregarOrden() {
        Orden seleccionada = tablaOrdenes.getSelectionModel().getSelectedItem();
        if (seleccionada == null || !confirmar("Marcar entregada",
                "¿Marcar la orden " + seleccionada.getCodigo() + " como entregada? Después solo podrás consultarla.")) {
            return;
        }

        try {
            if (repository.entregarOrden(seleccionada)) {
                seleccionada.marcarEntregada();
                filtrarOrdenes();
                tablaOrdenes.refresh();
                mensaje.setText("Orden marcada como entregada.");
            } else {
                recargarOrdenes();
                mensaje.setText("La orden ya no está disponible para entregar.");
            }
        } catch (IllegalStateException error) {
            mensaje.setText(error.getMessage());
        } catch (SQLException error) {
            mensaje.setText("No se pudo entregar la orden. " + error.getMessage());
        }
    }

    private boolean confirmar(String titulo, String texto) {
        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION, texto, ButtonType.OK, ButtonType.CANCEL);
        confirmacion.initOwner(tablaOrdenes.getScene().getWindow());
        confirmacion.setTitle(titulo);
        confirmacion.setHeaderText(titulo);
        return confirmacion.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK;
    }

    @FXML
    private void abrirClientes() {
        try {
            FXMLLoader cargador = cargarVista("vista-clientes.fxml");
            Parent contenido = cargador.load();
            ClientesController controlador = cargador.getController();
            controlador.configurarRepositorio(repository);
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
