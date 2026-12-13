package com.gymfuerza.controller;

import com.gymfuerza.model.EstadoPlan;
import com.gymfuerza.model.PlanCardio;
import com.gymfuerza.model.PlanEntrenamiento;
import com.gymfuerza.model.PlanMusculacion;
import com.gymfuerza.model.Socio;
import com.gymfuerza.service.GymService;
import java.util.List;
import java.util.Optional;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;
import javafx.scene.control.TextField;
import javafx.scene.control.TextInputDialog;
import javafx.stage.Stage;

public class PlanFormController {
    private GymService service;
    private PlanEntrenamiento planEditar;
    private boolean guardado = false;

    @FXML private ComboBox<String> cbTipo;
    @FXML private TextField txtCodigo;
    @FXML private TextField txtNombrePlan;
    @FXML private Spinner<Integer> spDuracion;
    @FXML private Spinner<Integer> spSesiones;
    @FXML private ComboBox<EstadoPlan> cbEstado;
    @FXML private ComboBox<Socio> cbSocio;
    @FXML private ComboBox<String> cbNivel;
    @FXML private Spinner<Integer> spEjercicios;
    @FXML private ComboBox<String> cbEquipo;
    @FXML private Spinner<Integer> spMinutos;

    @FXML
    public void initialize() {
        cbTipo.getItems().addAll("Musculación", "Cardio");
        cbTipo.getSelectionModel().selectFirst();

        spDuracion.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 12, 1));
        spSesiones.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 7, 3));

        cbNivel.getItems().addAll("Principiante", "Intermedio", "Avanzado");
        cbNivel.getSelectionModel().selectFirst();
        spEjercicios.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(4, 15, 6));

        cbEquipo.getItems().addAll("Cinta", "Bicicleta", "Eliptica");
        cbEquipo.getSelectionModel().selectFirst();
        spMinutos.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(15, 90, 30, 5));

        onCambioTipo();
    }

    public void configurar(GymService service, PlanEntrenamiento planEditar) {
        this.service = service;
        this.planEditar = planEditar;
        cargarSocios();

        if (planEditar == null) {
            cbEstado.getItems().clear();
            cbEstado.getItems().add(EstadoPlan.INSCRITO);
            cbEstado.getSelectionModel().selectFirst();
            cbEstado.setDisable(true);
        } else {
            cargarDatosEdicion();
        }
        onCambioTipo();
    }

    @FXML
    private void onCambioTipo() {
        boolean esMusculacion = cbTipo.getSelectionModel().getSelectedIndex() == 0;
        cbNivel.setDisable(!esMusculacion);
        spEjercicios.setDisable(!esMusculacion);

        cbEquipo.setDisable(esMusculacion);
        spMinutos.setDisable(esMusculacion);
    }

    private void cargarSocios() {
        try {
            cbSocio.getItems().clear();
            List<Socio> socios = service.obtenerSocios();
            for (int i = 0; i < socios.size(); i++) {
                cbSocio.getItems().add(socios.get(i));
            }
            if (!cbSocio.getItems().isEmpty() && cbSocio.getSelectionModel().getSelectedItem() == null) {
                cbSocio.getSelectionModel().selectFirst();
            }
        } catch (Exception ex) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de BD", "No se pudieron cargar los socios: " + ex.getMessage());
        }
    }

    private String pedirTexto(String titulo, String etiqueta) {
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle(titulo);
        dialog.setHeaderText(null);
        dialog.setContentText(etiqueta);
        Optional<String> res = dialog.showAndWait();
        if (res.isPresent()) {
            return res.get().trim();
        }
        return null;
    }

    @FXML
    private void onNuevoSocio() {
        String rut = pedirTexto("Nuevo Socio", "RUT (ej: 19548216-0):");
        if (rut == null || rut.isEmpty()) {
            return;
        }

        String nombre = pedirTexto("Nuevo Socio", "Nombre completo (3 a 100 caracteres):");
        if (nombre == null) {
            return;
        }

        String tel = pedirTexto("Nuevo Socio", "Teléfono (9 dígitos, ej: 956781234):");
        if (tel == null) {
            return;
        }

        try {
            Socio creado = service.registrarSocio(rut, nombre, tel);
            cargarSocios();
            for (int i = 0; i < cbSocio.getItems().size(); i++) {
                if (cbSocio.getItems().get(i).getRut().equals(creado.getRut())) {
                    cbSocio.getSelectionModel().select(i);
                    break;
                }
            }
            mostrarAlerta(Alert.AlertType.INFORMATION, "Socio registrado", "Socio registrado correctamente.");
        } catch (Exception ex) {
            mostrarAlerta(Alert.AlertType.WARNING, "Validación de Socio", ex.getMessage());
        }
    }

    private void cargarDatosEdicion() {
        txtCodigo.setText(planEditar.getCodigo());
        txtCodigo.setEditable(false);
        cbTipo.setDisable(true);

        txtNombrePlan.setText(planEditar.getNombrePlan());
        spDuracion.getValueFactory().setValue(planEditar.getDuracionMeses());
        spSesiones.getValueFactory().setValue(planEditar.getSesionesSemana());

        // R1: Solo permitir mantener el estado actual o avanzar al siguiente en orden
        cbEstado.getItems().clear();
        EstadoPlan actual = planEditar.getEstado();
        cbEstado.getItems().add(actual);
        EstadoPlan siguiente = actual.siguienteEstado();
        if (siguiente != null) {
            cbEstado.getItems().add(siguiente);
        }
        cbEstado.getSelectionModel().select(actual);

        for (int i = 0; i < cbSocio.getItems().size(); i++) {
            if (cbSocio.getItems().get(i).getRut().equals(planEditar.getSocio().getRut())) {
                cbSocio.getSelectionModel().select(i);
                break;
            }
        }

        if (planEditar instanceof PlanMusculacion) {
            PlanMusculacion pm = (PlanMusculacion) planEditar;
            cbTipo.getSelectionModel().select(0);
            cbNivel.getSelectionModel().select(pm.getNivel());
            spEjercicios.getValueFactory().setValue(pm.getEjerciciosSesion());
        } else if (planEditar instanceof PlanCardio) {
            PlanCardio pc = (PlanCardio) planEditar;
            cbTipo.getSelectionModel().select(1);
            cbEquipo.getSelectionModel().select(pc.getEquipo());
            spMinutos.getValueFactory().setValue(pc.getMinutosSesion());
        }
    }

    @FXML
    private void onGuardar() {
        try {
            String codigo = txtCodigo.getText();
            String nombre = txtNombrePlan.getText();
            int duracion = spDuracion.getValue().intValue();
            int sesiones = spSesiones.getValue().intValue();
            EstadoPlan estado = cbEstado.getSelectionModel().getSelectedItem();
            Socio socio = cbSocio.getSelectionModel().getSelectedItem();

            PlanEntrenamiento plan;
            if (cbTipo.getSelectionModel().getSelectedIndex() == 0) {
                plan = new PlanMusculacion(
                        codigo, nombre, duracion, sesiones, estado, socio,
                        cbNivel.getSelectionModel().getSelectedItem(),
                        spEjercicios.getValue().intValue()
                );
            } else {
                plan = new PlanCardio(
                        codigo, nombre, duracion, sesiones, estado, socio,
                        cbEquipo.getSelectionModel().getSelectedItem(),
                        spMinutos.getValue().intValue()
                );
            }

            if (planEditar == null) {
                service.registrarPlan(plan);
                mostrarAlerta(Alert.AlertType.INFORMATION, "Éxito", "Plan registrado exitosamente.");
            } else {
                service.editarPlan(plan, planEditar.getEstado());
                mostrarAlerta(Alert.AlertType.INFORMATION, "Éxito", "Plan actualizado exitosamente.");
            }

            guardado = true;
            cerrarVentana();
        } catch (Exception ex) {
            mostrarAlerta(Alert.AlertType.WARNING, "Validación", ex.getMessage());
        }
    }

    @FXML
    private void onCancelar() {
        cerrarVentana();
    }

    private void cerrarVentana() {
        Stage stage = (Stage) txtNombrePlan.getScene().getWindow();
        stage.close();
    }

    public boolean isGuardado() {
        return guardado;
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}
