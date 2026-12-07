package cl.duoc.patitassanas.controller;

import cl.duoc.patitassanas.bbdd.PersistenciaException;
import cl.duoc.patitassanas.dao.MascotaDAOImpl;
import cl.duoc.patitassanas.model.Gato;
import cl.duoc.patitassanas.model.Mascota;
import cl.duoc.patitassanas.model.Perro;
import cl.duoc.patitassanas.model.Tutor;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;

public class FormularioController {

    @FXML private Label lblTituloFormulario, lblMensajeForm;
    @FXML private TextField txtRutTutor, txtNombreTutor, txtTelefonoTutor;
    @FXML private TextField txtCodigoFicha, txtNombreMascota, txtEdad, txtPeso;
    @FXML private ComboBox<String> cmbTipo, cmbEstado;

    @FXML private HBox boxPerro, boxGato;
    @FXML private ComboBox<String> cmbTamano, cmbEstiloVida;
    @FXML private CheckBox chkVacuna, chkEsterilizado;
    @FXML private Button btnGuardar;

    private final MascotaDAOImpl dao = new MascotaDAOImpl();
    private Mascota mascotaEditando = null;
    private Runnable alGuardarCallback;

    @FXML
    public void initialize() {
        cmbTipo.setItems(FXCollections.observableArrayList("Perro", "Gato"));
        cmbEstado.setItems(FXCollections.observableArrayList("En espera", "En consulta", "En observación", "Alta médica"));
        cmbEstado.setValue("En espera");
        cmbEstado.setDisable(true);

        cmbTamano.setItems(FXCollections.observableArrayList("Pequeño", "Mediano", "Grande"));
        cmbEstiloVida.setItems(FXCollections.observableArrayList("Interior", "Exterior"));

        boxPerro.setDisable(true);
        boxGato.setDisable(true);

        cmbTipo.setOnAction(e -> {
            boolean esPerro = "Perro".equals(cmbTipo.getValue());
            boxPerro.setDisable(!esPerro);
            boxGato.setDisable(esPerro);
            validarTodoEnTiempoReal();
        });

        txtRutTutor.textProperty().addListener((o, a, b) -> validarTodoEnTiempoReal());
        txtNombreTutor.textProperty().addListener((o, a, b) -> validarTodoEnTiempoReal());
        txtTelefonoTutor.textProperty().addListener((o, a, b) -> validarTodoEnTiempoReal());
        txtCodigoFicha.textProperty().addListener((o, a, b) -> validarTodoEnTiempoReal());
        txtNombreMascota.textProperty().addListener((o, a, b) -> validarTodoEnTiempoReal());
        txtEdad.textProperty().addListener((o, a, b) -> validarTodoEnTiempoReal());
        txtPeso.textProperty().addListener((o, a, b) -> validarTodoEnTiempoReal());
        cmbTamano.valueProperty().addListener((o, a, b) -> validarTodoEnTiempoReal());
        cmbEstiloVida.valueProperty().addListener((o, a, b) -> validarTodoEnTiempoReal());

        btnGuardar.setDisable(true);
    }

    private void validarTodoEnTiempoReal() {
        String primerError = null;

        boolean rutOk = txtRutTutor.getText() != null && txtRutTutor.getText().trim().matches("\\d{7,8}-[\\dkK]");
        if (!rutOk) primerError = "RUT inválido (ejemplo: 12345678-9).";

        boolean nomTutorOk = txtNombreTutor.getText() != null && !txtNombreTutor.getText().trim().isEmpty();
        if (primerError == null && !nomTutorOk) primerError = "Ingrese el nombre completo del tutor.";

        boolean telOk = txtTelefonoTutor.getText() != null && txtTelefonoTutor.getText().trim().matches("\\d{9}");
        if (primerError == null && !telOk) primerError = "El teléfono debe tener 9 dígitos numéricos.";

        boolean codOk = txtCodigoFicha.getText() != null && txtCodigoFicha.getText().trim().matches("VET-[A-Z]{3}\\d{3}");
        if (primerError == null && !codOk) primerError = "Código inválido: debe ser VET-XXX000 (ej: VET-PER104).";

        boolean tipoOk = cmbTipo.getValue() != null;
        if (primerError == null && !tipoOk) primerError = "Seleccione el tipo de mascota (Perro o Gato).";

        boolean nomMascotaOk = txtNombreMascota.getText() != null && !txtNombreMascota.getText().trim().isEmpty();
        if (primerError == null && !nomMascotaOk) primerError = "Ingrese el nombre de la mascota.";

        boolean edadOk = false;
        try {
            int edad = Integer.parseInt(txtEdad.getText().trim());
            edadOk = (edad >= 0 && edad <= 30);
        } catch (Exception ignored) {}
        if (primerError == null && !edadOk) primerError = "La edad debe ser un número entero entre 0 y 30 años.";

        boolean pesoOk = false;
        try {
            double peso = Double.parseDouble(txtPeso.getText().trim().replace(",", "."));
            pesoOk = (peso > 0.0 && peso <= 100.0);
        } catch (Exception ignored) {}
        if (primerError == null && !pesoOk) primerError = "El peso debe ser mayor a 0,0 y hasta 100,0 kg.";

        boolean especificoOk = false;
        if ("Perro".equals(cmbTipo.getValue())) {
            especificoOk = cmbTamano.getValue() != null;
            if (primerError == null && !especificoOk) primerError = "Seleccione el tamaño del perro.";
        } else if ("Gato".equals(cmbTipo.getValue())) {
            especificoOk = cmbEstiloVida.getValue() != null;
            if (primerError == null && !especificoOk) primerError = "Seleccione el estilo de vida del gato.";
        }

        boolean formularioValido = rutOk && nomTutorOk && telOk && codOk && tipoOk && nomMascotaOk && edadOk && pesoOk && especificoOk;
        btnGuardar.setDisable(!formularioValido);

        if (formularioValido) {
            lblMensajeForm.getStyleClass().setAll("msg-exito");
            lblMensajeForm.setText("✔ Todos los datos son válidos. Puede guardar la ficha.");
        } else {
            lblMensajeForm.getStyleClass().setAll("msg-error");
            lblMensajeForm.setText("⚠ " + primerError);
        }
    }

    public void setAlGuardarCallback(Runnable callback) {
        this.alGuardarCallback = callback;
    }

    public void cargarParaEdicion(Mascota m) {
        this.mascotaEditando = m;
        lblTituloFormulario.setText("Editar Ficha Clínica: " + m.getCodigoFicha());

        txtCodigoFicha.setText(m.getCodigoFicha());
        txtCodigoFicha.setDisable(true);
        cmbTipo.setValue(m.getTipo());
        cmbTipo.setDisable(true);

        txtNombreMascota.setText(m.getNombre());
        txtEdad.setText(String.valueOf(m.getEdad()));
        txtPeso.setText(String.valueOf(m.getPeso()));
        cmbEstado.setValue(m.getEstado());
        cmbEstado.setDisable(false);

        txtRutTutor.setText(m.getTutor().getRut());
        txtRutTutor.setDisable(true);
        txtNombreTutor.setText(m.getTutor().getNombreCompleto());
        txtTelefonoTutor.setText(m.getTutor().getTelefono());

        if (m instanceof Perro p) {
            boxPerro.setDisable(false);
            boxGato.setDisable(true);
            cmbTamano.setValue(p.getTamano());
            chkVacuna.setSelected(p.isVacunaAntirrabica());
        } else if (m instanceof Gato g) {
            boxPerro.setDisable(true);
            boxGato.setDisable(false);
            cmbEstiloVida.setValue(g.getEstiloVida());
            chkEsterilizado.setSelected(g.isEsterilizado());
        }
        validarTodoEnTiempoReal();
    }

    @FXML
    private void onGuardar() {
        try {
            int edad = Integer.parseInt(txtEdad.getText().trim());
            double peso = Double.parseDouble(txtPeso.getText().trim().replace(",", "."));

            Tutor tutor = new Tutor(txtRutTutor.getText(), txtNombreTutor.getText(), txtTelefonoTutor.getText());
            String codigo = txtCodigoFicha.getText();
            String nombre = txtNombreMascota.getText();
            String estado = (mascotaEditando == null) ? "En espera" : cmbEstado.getValue();

            Mascota mascota;
            if ("Perro".equals(cmbTipo.getValue())) {
                mascota = new Perro(codigo, nombre, edad, peso, estado, tutor,
                        cmbTamano.getValue(), chkVacuna.isSelected());
            } else {
                mascota = new Gato(codigo, nombre, edad, peso, estado, tutor,
                        cmbEstiloVida.getValue(), chkEsterilizado.isSelected());
            }

            if (mascotaEditando == null) {
                dao.insertar(mascota);
            } else {
                dao.actualizarEstadoYDatos(mascota);
            }

            if (alGuardarCallback != null) alGuardarCallback.run();
            cerrarVentana();
        } catch (IllegalArgumentException | PersistenciaException e) {
            lblMensajeForm.getStyleClass().setAll("msg-error");
            lblMensajeForm.setText("❌ " + e.getMessage());
        }
    }

    @FXML
    private void onCancelar() {
        cerrarVentana();
    }

    private void cerrarVentana() {
        Stage stage = (Stage) txtCodigoFicha.getScene().getWindow();
        stage.close();
    }
}