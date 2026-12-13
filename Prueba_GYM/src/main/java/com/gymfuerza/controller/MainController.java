package com.gymfuerza.controller;

import com.gymfuerza.model.EstadoPlan;
import com.gymfuerza.model.PlanEntrenamiento;
import com.gymfuerza.service.GymService;
import java.io.IOException;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.Modality;
import javafx.stage.Stage;

public class MainController {
    private final GymService service = new GymService();
    private List<PlanEntrenamiento> planesCargados = new ArrayList<>();
    private final ObservableList<PlanEntrenamiento> filasVisibles = FXCollections.observableArrayList();

    @FXML private Label lblResumen;
    @FXML private TextField txtBuscar;
    @FXML private TableView<PlanEntrenamiento> tablaPlanes;
    @FXML private TableColumn<PlanEntrenamiento, String> colCodigo;
    @FXML private TableColumn<PlanEntrenamiento, String> colTipo;
    @FXML private TableColumn<PlanEntrenamiento, String> colNombre;
    @FXML private TableColumn<PlanEntrenamiento, String> colSocio;
    @FXML private TableColumn<PlanEntrenamiento, String> colEstado;
    @FXML private TableColumn<PlanEntrenamiento, String> colCosto;
    @FXML private TableColumn<PlanEntrenamiento, String> colExigencia;

    @FXML
    public void initialize() {
        final NumberFormat formatoCLP = NumberFormat.getCurrencyInstance(new Locale("es", "CL"));

        colCodigo.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getCodigo()));
        colTipo.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getTipoNombre()));
        colNombre.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getNombrePlan()));
        colSocio.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getSocio().toString()));
        colEstado.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getEstado().getEtiqueta()));
        colCosto.setCellValueFactory(cellData -> new SimpleStringProperty(formatoCLP.format(cellData.getValue().calcularCostoMensual())));
        colExigencia.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().evaluarProgreso()));

        tablaPlanes.setItems(filasVisibles);

        // I2: Aplicar clase CSS segun estado de cada fila
        tablaPlanes.setRowFactory(tv -> new TableRow<PlanEntrenamiento>() {
            @Override
            protected void updateItem(PlanEntrenamiento item, boolean empty) {
                super.updateItem(item, empty);
                getStyleClass().removeAll("fila-inscrito", "fila-en-curso", "fila-finalizado");
                if (item != null && !empty) {
                    if (item.getEstado() == EstadoPlan.INSCRITO) {
                        getStyleClass().add("fila-inscrito");
                    } else if (item.getEstado() == EstadoPlan.EN_CURSO) {
                        getStyleClass().add("fila-en-curso");
                    } else if (item.getEstado() == EstadoPlan.FINALIZADO) {
                        getStyleClass().add("fila-finalizado");
                    }
                }
            }
        });

        txtBuscar.textProperty().addListener(new ChangeListener<String>() {
            @Override
            public void changed(ObservableValue<? extends String> obs, String oldVal, String newVal) {
                filtrarTabla();
            }
        });

        cargarDatosDesdeBD();
    }

    private void cargarDatosDesdeBD() {
        try {
            planesCargados = service.obtenerPlanes();
            filtrarTabla();
        } catch (Exception ex) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de Conexión MySQL",
                    "No se pudo conectar con MySQL en XAMPP Verifica que MySQL esté iniciado y que exista la BD ymfuerza_db Detalle: " + ex.getMessage());
        }
    }

    private void filtrarTabla() {
        String filtro = "";
        if (txtBuscar.getText() != null) {
            filtro = txtBuscar.getText().trim().toLowerCase();
        }

        filasVisibles.clear();
        NumberFormat formatoCLP = NumberFormat.getCurrencyInstance(new Locale("es", "CL"));
        int cantidad = 0;
        int totalMensual = 0;

        for (int i = 0; i < planesCargados.size(); i++) {
            PlanEntrenamiento p = planesCargados.get(i);
            boolean coincide = filtro.isEmpty()
                    || p.getCodigo().toLowerCase().contains(filtro)
                    || p.getSocio().getRut().toLowerCase().contains(filtro)
                    || p.getSocio().getNombreCompleto().toLowerCase().contains(filtro);

            if (coincide) {
                filasVisibles.add(p);
                cantidad++;
                totalMensual = totalMensual + p.calcularCostoMensual();
            }
        }

        lblResumen.setText("Planes mostrados: " + cantidad + " | Total mensual: " + formatoCLP.format(totalMensual));
    }

    @FXML
    private void onNuevoPlan() {
        abrirFormulario(null);
    }

    @FXML
    private void onEditarPlan() {
        PlanEntrenamiento seleccionado = tablaPlanes.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta(Alert.AlertType.INFORMATION, "Aviso", "Selecciona un plan de la tabla primero.");
            return;
        }
        // R1: No permitir editar planes en estado Finalizado
        if (seleccionado.getEstado() == EstadoPlan.FINALIZADO) {
            mostrarAlerta(Alert.AlertType.WARNING, "Regla R1", "Un plan en estado Finalizado no se puede editar.");
            return;
        }
        abrirFormulario(seleccionado);
    }

    @FXML
    private void onEliminarPlan() {
        PlanEntrenamiento seleccionado = tablaPlanes.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta(Alert.AlertType.INFORMATION, "Aviso", "Selecciona un plan de la tabla primero.");
            return;
        }
        // R1: No permitir eliminar planes en estado Finalizado
        if (seleccionado.getEstado() == EstadoPlan.FINALIZADO) {
            mostrarAlerta(Alert.AlertType.WARNING, "Regla R1", "Un plan en estado Finalizado no se puede eliminar.");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirmar Eliminación");
        confirm.setHeaderText(null);
        confirm.setContentText("¿Estás seguro de eliminar el plan " + seleccionado.getCodigo() + " (" + seleccionado.getNombrePlan() + ")?");

        if (confirm.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
            try {
                service.eliminarPlan(seleccionado);
                cargarDatosDesdeBD();
                mostrarAlerta(Alert.AlertType.INFORMATION, "Éxito", "Plan eliminado correctamente.");
            } catch (Exception ex) {
                mostrarAlerta(Alert.AlertType.ERROR, "Error al eliminar", ex.getMessage());
            }
        }
    }

    private void abrirFormulario(PlanEntrenamiento planEditar) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/PlanFormView.fxml"));
            Parent root = loader.load();

            PlanFormController controller = loader.getController();
            controller.configurar(service, planEditar);

            Stage stage = new Stage();
            stage.setTitle(planEditar == null ? "Registrar Nuevo Plan" : "Editar Plan " + planEditar.getCodigo());
            stage.initModality(Modality.APPLICATION_MODAL);
            Scene scene = new Scene(root);
            scene.getStylesheets().add(getClass().getResource("/css/estilos.css").toExternalForm());
            stage.setScene(scene);
            stage.showAndWait();

            if (controller.isGuardado()) {
                cargarDatosDesdeBD();
            }
        } catch (IOException ex) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de Vista", "No se pudo abrir el formulario FXML: " + ex.getMessage());
        }
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}
