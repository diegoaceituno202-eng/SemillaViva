package cl.duoc.semillaviva.controller;

import cl.duoc.semillaviva.dao.MuestraDAO;
import cl.duoc.semillaviva.dao.MuestraDAOImpl;
import cl.duoc.semillaviva.dao.PersistenciaException;
import cl.duoc.semillaviva.model.*;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.util.function.Function;

/** Controlador de la ventana. Accede a los datos solo a través de MuestraDAO. */
public class MainController {

    private final MuestraDAO dao = new MuestraDAOImpl();
    // TAREA: asigna aquí tu implementación (= new MuestraDAOImpl();). No modifiques el resto.


    @FXML private ComboBox<String> cbTipo, cbTemporada, cbRareza, cbSustrato;
    @FXML private ComboBox<Custodio> cbCustodio;
    @FXML private TextField txtCodigo, txtNombre, txtEspecie, txtCantidad, txtGerminacion, txtLargo;
    @FXML private CheckBox chkEstratificacion;
    @FXML private Button btnRegistrar, btnCancelar;
    @FXML private TableView<MuestraBotanica> tabla;
    @FXML private TableColumn<MuestraBotanica, String> colCodigo, colTipo, colNombre, colCantidad,
            colCustodio, colPuntaje, colEstado, colVigente;
    @FXML private Label lblMensaje;

    private MuestraBotanica enEdicion;

    @FXML
    private void initialize() {
        cbTipo.getItems().setAll(Semilla.TIPO, Esqueje.TIPO);
        cbTemporada.getItems().setAll("Primavera", "Verano", "Otoño", "Invierno");
        cbRareza.getItems().setAll("Común", "Poco común", "Rara");
        cbSustrato.getItems().setAll("Turba", "Perlita", "FibraCoco", "Agua");
        cbTipo.valueProperty().addListener((o, a, n) -> habilitarPorTipo());
        columna(colCodigo, MuestraBotanica::getCodigo);
        columna(colTipo, MuestraBotanica::getTipo);
        columna(colNombre, MuestraBotanica::getNombreComun);
        columna(colCantidad, m -> String.valueOf(m.getCantidad()));
        columna(colCustodio, m -> m.getCustodio().nombreCompleto());
        columna(colPuntaje, m -> String.format("%.1f", m.calcularPuntaje()));
        columna(colEstado, m -> m.getEstado().name());
        columna(colVigente, m -> m.verificarVigencia() ? "Sí" : "No");
        tabla.setPlaceholder(new Label("No hay muestras para mostrar."));
        limpiar();
        if (hayDao()) {
            try {
                cbCustodio.getItems().setAll(dao.obtenerCustodios());
                cargarTabla();
            } catch (PersistenciaException e) {
                mensaje("Error al leer la información: " + e.getMessage());
            }
        }
    }

    private void columna(TableColumn<MuestraBotanica, String> col, Function<MuestraBotanica, String> dato) {
        col.setCellValueFactory(c -> new SimpleStringProperty(dato.apply(c.getValue())));
    }

    @FXML
    private void onRegistrar() {
        if (!hayDao()) return;
        try {
            MuestraBotanica m = leerFormulario();
            String accion;
            if (enEdicion == null) {
                dao.insertar(m);
                accion = " registrada.";
            } else {
                m.setId(enEdicion.getId());
                m.setEstado(enEdicion.getEstado());
                m.setFechaRegistro(enEdicion.getFechaRegistro());
                dao.actualizar(m);
                accion = " actualizada.";
            }
            cargarTabla();
            limpiar();
            mensaje(m.getCodigo() + accion);
        } catch (IllegalArgumentException | PersistenciaException e) {
            mensaje(e.getMessage());
        }
    }

    private MuestraBotanica leerFormulario() {
        if (cbTipo.getValue() == null) throw new IllegalArgumentException("Selecciona el tipo.");
        int cantidad = entero(txtCantidad, "cantidad");
        if (Semilla.TIPO.equals(cbTipo.getValue())) {
            return new Semilla(txtCodigo.getText(), txtNombre.getText(), txtEspecie.getText(), cantidad,
                    cbTemporada.getValue(), cbRareza.getValue(), cbCustodio.getValue(),
                    entero(txtGerminacion, "germinación"), chkEstratificacion.isSelected());
        }
        return new Esqueje(txtCodigo.getText(), txtNombre.getText(), txtEspecie.getText(), cantidad,
                cbTemporada.getValue(), cbRareza.getValue(), cbCustodio.getValue(),
                entero(txtLargo, "largo"), cbSustrato.getValue());
    }

    private int entero(TextField campo, String nombre) {
        try {
            return Integer.parseInt(campo.getText().trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("El campo " + nombre + " debe ser un número entero.");
        }
    }

    private MuestraBotanica seleccionada() {
        MuestraBotanica m = tabla.getSelectionModel().getSelectedItem();
        if (m == null) mensaje("Selecciona una muestra de la tabla.");
        return m;
    }

    @FXML
    private void onEditar() {
        MuestraBotanica m = seleccionada();
        if (m == null) return;
        enEdicion = m;
        cbTipo.setValue(m.getTipo());
        cbTipo.setDisable(true);
        txtCodigo.setText(m.getCodigo());
        txtNombre.setText(m.getNombreComun());
        txtEspecie.setText(m.getEspecie());
        txtCantidad.setText(String.valueOf(m.getCantidad()));
        cbTemporada.setValue(m.getTemporadaSiembra());
        cbRareza.setValue(m.getRareza());
        cbCustodio.setValue(m.getCustodio());
        if (m instanceof Semilla s) {
            txtGerminacion.setText(String.valueOf(s.getPorcentajeGerminacion()));
            chkEstratificacion.setSelected(s.isRequiereEstratificacion());
        } else if (m instanceof Esqueje e) {
            txtLargo.setText(String.valueOf(e.getLargoCm()));
            cbSustrato.setValue(e.getSustratoRecomendado());
        }
        btnRegistrar.setText("Guardar cambios");
        btnCancelar.setDisable(false);
        mensaje("Editando " + m.getCodigo() + ".");
    }

    @FXML
    private void onCancelar() {
        limpiar();
        mensaje("Edición cancelada.");
    }

    @FXML
    private void onEliminar() {
        MuestraBotanica m = seleccionada();
        if (m == null || !hayDao()) return;
        try {
            dao.eliminar(m.getId());
            cargarTabla();
            limpiar();
            mensaje(m.getCodigo() + " eliminada.");
        } catch (PersistenciaException e) {
            mensaje(e.getMessage());
        }
    }

    @FXML
    private void onAvanzar() {
        MuestraBotanica m = seleccionada();
        if (m == null) return;
        cambiarEstado(m, switch (m.getEstado()) {
            case CATALOGADA -> EstadoMuestra.RESERVADA;
            case RESERVADA -> EstadoMuestra.ENTREGADA;
            default -> EstadoMuestra.DEVUELTA;
        });
    }

    @FXML
    private void onCerrar() {
        MuestraBotanica m = seleccionada();
        if (m != null) cambiarEstado(m, EstadoMuestra.CERRADA);
    }

    private void cambiarEstado(MuestraBotanica m, EstadoMuestra nuevo) {
        if (!hayDao()) return;
        EstadoMuestra anterior = m.getEstado();
        if (!anterior.puedePasarA(nuevo)) {
            mensaje("No se puede pasar de " + anterior + " a " + nuevo + ".");
            return;
        }
        try {
            m.setEstado(nuevo);
            dao.actualizar(m);
            cargarTabla();
            limpiar();
            mensaje(m.getCodigo() + " ahora está " + nuevo + ".");
        } catch (PersistenciaException e) {
            m.setEstado(anterior);
            mensaje(e.getMessage());
        }
    }

    private void cargarTabla() throws PersistenciaException {
        tabla.setItems(FXCollections.observableArrayList(dao.obtenerTodos()));
    }

    private boolean hayDao() {
        if (dao == null) mensaje("Aún no hay una implementación de MuestraDAO asignada en MainController.");
        return dao != null;
    }

    private void habilitarPorTipo() {
        boolean semilla = Semilla.TIPO.equals(cbTipo.getValue());
        boolean esqueje = Esqueje.TIPO.equals(cbTipo.getValue());
        txtGerminacion.setDisable(!semilla);
        chkEstratificacion.setDisable(!semilla);
        txtLargo.setDisable(!esqueje);
        cbSustrato.setDisable(!esqueje);
    }

    private void limpiar() {
        enEdicion = null;
        cbTipo.setDisable(false);
        for (ComboBox<?> c : new ComboBox<?>[]{cbTipo, cbTemporada, cbRareza, cbSustrato, cbCustodio}) c.setValue(null);
        for (TextField t : new TextField[]{txtCodigo, txtNombre, txtEspecie, txtCantidad, txtGerminacion, txtLargo}) t.clear();
        chkEstratificacion.setSelected(false);
        btnRegistrar.setText("Registrar");
        btnCancelar.setDisable(true);
        habilitarPorTipo();
        tabla.getSelectionModel().clearSelection();
    }

    private void mensaje(String texto) {
        lblMensaje.setText(texto);
    }
}
