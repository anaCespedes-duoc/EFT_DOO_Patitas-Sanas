package cl.duoc.patitassanas.controller;

import cl.duoc.patitassanas.MainApp;
import cl.duoc.patitassanas.bbdd.PersistenciaException;
import cl.duoc.patitassanas.dao.MascotaDAOImpl;
import cl.duoc.patitassanas.model.Mascota;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.Optional;

public class ClinicaController {

    @FXML private TextField txtBuscar;
    @FXML private TableView<Mascota> tablaMascotas;
    @FXML private TableColumn<Mascota, String> colCodigo, colTipo, colNombre, colDetalle, colRutTutor, colTutor, colTelefono, colEstado;
    @FXML private TableColumn<Mascota, Integer> colEdad;
    @FXML private TableColumn<Mascota, Double> colPeso, colCosto;
    @FXML private Label lblMensaje;

    private final MascotaDAOImpl dao = new MascotaDAOImpl();
    private final ObservableList<Mascota> listaMaestra = FXCollections.observableArrayList();
    private FilteredList<Mascota> listaFiltrada;

    @FXML
    public void initialize() {
        colCodigo.setCellValueFactory(new PropertyValueFactory<>("codigoFicha"));
        colTipo.setCellValueFactory(new PropertyValueFactory<>("tipo"));
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colEdad.setCellValueFactory(new PropertyValueFactory<>("edad"));
        colPeso.setCellValueFactory(new PropertyValueFactory<>("peso"));
        colDetalle.setCellValueFactory(new PropertyValueFactory<>("detalleEspecifico"));
        colRutTutor.setCellValueFactory(new PropertyValueFactory<>("rutTutor"));
        colTutor.setCellValueFactory(new PropertyValueFactory<>("nombreTutor"));
        colTelefono.setCellValueFactory(new PropertyValueFactory<>("telefonoTutor"));
        colEstado.setCellValueFactory(new PropertyValueFactory<>("estado"));
        colCosto.setCellValueFactory(new PropertyValueFactory<>("costoAtencion"));

        tablaMascotas.setRowFactory(tv -> new TableRow<>() {
            @Override
            protected void updateItem(Mascota item, boolean empty) {
                super.updateItem(item, empty);
                if (item == null || empty) {
                    setStyle("");
                } else {
                    switch (item.getEstado()) {
                        case "En espera" -> setStyle("-fx-background-color: #FFE0B2;");
                        case "En consulta" -> setStyle("-fx-background-color: #C8E6C9;");
                        case "En observación" -> setStyle("-fx-background-color: #F8BBD0;");
                        case "Alta médica" -> setStyle("-fx-background-color: #BBDEFB;");
                        default -> setStyle("");
                    }
                }
            }
        });

        listaFiltrada = new FilteredList<>(listaMaestra, p -> true);
        txtBuscar.textProperty().addListener((obs, oldVal, filtro) -> {
            String texto = (filtro == null) ? "" : filtro.trim().toLowerCase();
            listaFiltrada.setPredicate(m -> {
                if (texto.isEmpty()) return true;
                return m.getCodigoFicha().toLowerCase().contains(texto)
                        || m.getNombreTutor().toLowerCase().contains(texto)
                        || m.getRutTutor().toLowerCase().contains(texto);
            });
        });

        tablaMascotas.setItems(listaFiltrada);
        recargarTabla();
    }

    @FXML private void onMarcarEspera() { cambiarEstadoSeleccionado("En espera"); }
    @FXML private void onMarcarConsulta() { cambiarEstadoSeleccionado("En consulta"); }
    @FXML private void onMarcarObservacion() { cambiarEstadoSeleccionado("En observación"); }
    @FXML private void onMarcarAlta() { cambiarEstadoSeleccionado("Alta médica"); }

    private void cambiarEstadoSeleccionado(String nuevoEstado) {
        Mascota seleccionada = tablaMascotas.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarError("Seleccione primero una mascota en la tabla para cambiar su estado.");
            return;
        }
        try {
            seleccionada.setEstado(nuevoEstado);
            dao.actualizarEstadoYDatos(seleccionada);
            recargarTabla();
            mostrarExito("Ficha " + seleccionada.getCodigoFicha() + " actualizada a: " + nuevoEstado);
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onAbrirNuevo() {
        abrirVentanaFormulario(null);
    }

    @FXML
    private void onAbrirEditar() {
        Mascota seleccionada = tablaMascotas.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarError("Seleccione una mascota de la tabla para editar.");
            return;
        }
        abrirVentanaFormulario(seleccionada);
    }

    private void abrirVentanaFormulario(Mascota mascotaAEditar) {
        try {
            FXMLLoader loader = new FXMLLoader(MainApp.class.getResource("formulario-view.fxml"));
            Scene scene = new Scene(loader.load());

            FormularioController controller = loader.getController();
            controller.setAlGuardarCallback(() -> {
                recargarTabla();
                mostrarExito(mascotaAEditar == null
                        ? "Nueva atención clínica registrada correctamente."
                        : "Ficha " + mascotaAEditar.getCodigoFicha() + " actualizada correctamente.");
            });

            if (mascotaAEditar != null) {
                controller.cargarParaEdicion(mascotaAEditar);
            }

            Stage modal = new Stage();
            modal.setTitle(mascotaAEditar == null ? "Registrar Atención" : "Editar Ficha");
            modal.initModality(Modality.APPLICATION_MODAL);
            modal.setScene(scene);
            modal.showAndWait();
        } catch (IOException e) {
            mostrarError("No se pudo abrir la ventana del formulario: " + e.getMessage());
        }
    }

    @FXML
    private void onEliminar() {
        Mascota seleccionada = tablaMascotas.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarError("Seleccione una fila de la tabla para eliminar.");
            return;
        }

        Alert alerta = new Alert(Alert.AlertType.CONFIRMATION);
        alerta.setTitle("Confirmar Eliminación");
        alerta.setHeaderText("¿Está seguro de eliminar la ficha " + seleccionada.getCodigoFicha() + "?");
        alerta.setContentText("Mascota: " + seleccionada.getNombre() + " | Tutor: " + seleccionada.getNombreTutor());

        Optional<ButtonType> respuesta = alerta.showAndWait();
        if (respuesta.isPresent() && respuesta.get() == ButtonType.OK) {
            try {
                dao.eliminar(seleccionada.getCodigoFicha());
                recargarTabla();
                mostrarExito("Ficha " + seleccionada.getCodigoFicha() + " eliminada correctamente.");
            } catch (PersistenciaException e) {
                mostrarError(e.getMessage());
            }
        }
    }

    private void recargarTabla() {
        try {
            listaMaestra.setAll(dao.obtenerTodos());
            tablaMascotas.refresh();
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    private void mostrarError(String msg) {
        lblMensaje.getStyleClass().setAll("msg-error");
        lblMensaje.setText("❌ " + msg);
    }

    private void mostrarExito(String msg) {
        lblMensaje.getStyleClass().setAll("msg-exito");
        lblMensaje.setText("✔ " + msg);
    }
}
