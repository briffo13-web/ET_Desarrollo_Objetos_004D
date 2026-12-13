package com.gymfuerza.controller;

import com.gymfuerza.model.EstadoPlan;
import com.gymfuerza.model.PlanEntrenamiento;
import com.gymfuerza.service.GymService;
import java.io.IOException;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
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
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableColumn.CellDataFeatures;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.util.Callback;

public class MainController {
    private final GymService service = new GymService();
    private List<PlanEntrenamiento> planesCargados = new ArrayList<PlanEntrenamiento>();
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

        colCodigo.setCellValueFactory(new Callback<CellDataFeatures<PlanEntrenamiento, String>, ObservableValue<String>>() {
            @Override
            public ObservableValue<String> call(CellDataFeatures<PlanEntrenamiento, String> data) {
                return new SimpleStringProperty(data.getValue().getCodigo());
            }
        });

        colTipo.setCellValueFactory(new Callback<CellDataFeatures<PlanEntrenamiento, String>, ObservableValue<String>>() {
            @Override
            public ObservableValue<String> call(CellDataFeatures<PlanEntrenamiento, String> data) {
                return new SimpleStringProperty(data.getValue().getTipoNombre());
            }
        });

        colNombre.setCellValueFactory(new Callback<CellDataFeatures<PlanEntrenamiento, String>, ObservableValue<String>>() {
            @Override
            public ObservableValue<String> call(CellDataFeatures<PlanEntrenamiento, String> data) {
                return new SimpleStringProperty(data.getValue().getNombrePlan());
            }
        });

        colSocio.setCellValueFactory(new Callback<CellDataFeatures<PlanEntrenamiento, String>, ObservableValue<String>>() {
            @Override
            public ObservableValue<String> call(CellDataFeatures<PlanEntrenamiento, String> data) {
                return new SimpleStringProperty(data.getValue().getSocio().toString());
            }
        });

        colEstado.setCellValueFactory(new Callback<CellDataFeatures<PlanEntrenamiento, String>, ObservableValue<String>>() {
            @Override
            public ObservableValue<String> call(CellDataFeatures<PlanEntrenamiento, String> data) {
                return new SimpleStringProperty(data.getValue().getEstado().getEtiqueta());
            }
        });

        colCosto.setCellValueFactory(new Callback<CellDataFeatures<PlanEntrenamiento, String>, ObservableValue<String>>() {
            @Override
            public ObservableValue<String> call(CellDataFeatures<PlanEntrenamiento, String> data) {
                return new SimpleStringProperty(formatoCLP.format(data.getValue().calcularCostoMensual()));
            }
        });

        colExigencia.setCellValueFactory(new Callback<CellDataFeatures<PlanEntrenamiento, String>, ObservableValue<String>>() {
            @Override
            public ObservableValue<String> call(CellDataFeatures<PlanEntrenamiento, String> data) {
                return new SimpleStringProperty(data.getValue().evaluarProgreso());
            }
        });

        // I2: Colorear celdas de estado directamente sin CSS externo
        colEstado.setCellFactory(new Callback<TableColumn<PlanEntrenamiento, String>, TableCell<PlanEntrenamiento, String>>() {
            @Override
            public TableCell<PlanEntrenamiento, String> call(TableColumn<PlanEntrenamiento, String> param) {
                return new TableCell<PlanEntrenamiento, String>() {
                    @Override
                    protected void updateItem(String item, boolean empty) {
                        super.updateItem(item, empty);
                        if (empty || item == null) {
                            setText(null);
                            setStyle("");
                        } else {
                            setText(item);
                            if ("Inscrito".equalsIgnoreCase(item)) {
                                setStyle("-fx-background-color: #d6ecff; -fx-text-fill: #0d3b66; -fx-font-weight: bold;");
                            } else if ("En curso".equalsIgnoreCase(item)) {
                                setStyle("-fx-background-color: #d4f4dd; -fx-text-fill: #14532d; -fx-font-weight: bold;");
                            } else if ("Finalizado".equalsIgnoreCase(item)) {
                                setStyle("-fx-background-color: #e2e8f0; -fx-text-fill: #334155; -fx-font-weight: bold;");
                            } else {
                                setStyle("");
                            }
                        }
                    }
                };
            }
        });

        tablaPlanes.setItems(filasVisibles);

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
                    "No se pudo conectar con MySQL en XAMPP.\nVerifica que MySQL esté iniciado y que exista la BD 'gymfuerza_db'.\nDetalle: " + ex.getMessage());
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

        Optional<ButtonType> resultado = confirm.showAndWait();
        if (resultado.isPresent() && resultado.get() == ButtonType.OK) {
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
            if (planEditar == null) {
                stage.setTitle("Registrar Nuevo Plan");
            } else {
                stage.setTitle("Editar Plan " + planEditar.getCodigo());
            }
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setScene(new Scene(root));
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
