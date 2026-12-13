package controller;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.collections.ObservableList;
import model.Inferior;
import model.Prenda;
import model.Proveedor;
import model.Superior;

import repository.PrendaJdbcRepository;
import repository.ProveedorJdbcRepository;

import java.sql.SQLException;
import java.util.List;
import controller.ProveedorController;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.stage.Modality;
import java.io.IOException;

public class FormularioPrendaController {

    @FXML
    private Label lblTitulo;
    @FXML
    private void abrirNuevoProveedor() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/view/Proveedor.fxml")
            );
            Scene scene = new Scene(loader.load());
            ProveedorController controlador = loader.getController();
            controlador.setAlRegistrarProveedor(proveedor -> {
                cargarProveedores();
                cmbProveedor.setValue(proveedor);
            });
            Stage ventana = new Stage();
            ventana.setTitle("Nuevo proveedor");
            ventana.setScene(scene);
            ventana.initModality(javafx.stage.Modality.APPLICATION_MODAL);
            ventana.initOwner(cmbProveedor.getScene().getWindow());
            ventana.showAndWait();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private TextField txtCodigo;

    @FXML
    private TextField txtNombre;

    @FXML
    private TextField txtPrecio;

    @FXML
    private ComboBox<Proveedor> cmbProveedor;

    @FXML
    private ComboBox<String> cmbTipo;

    @FXML
    private ComboBox<String> cmbEstado;

    @FXML
    private GridPane panelEspecifico;

    private ComboBox<String> cmbTalla;
    private ComboBox<String> cmbManga;
    private TextField txtCintura;
    private ComboBox<String> cmbCorte;

    private final PrendaJdbcRepository repositorioPrenda =
            new PrendaJdbcRepository();

    private final ProveedorJdbcRepository repositorioProveedor =
            new ProveedorJdbcRepository();

    private Prenda prendaEnEdicion;

    private boolean guardado = false;

    @FXML
    public void initialize() {

        cmbTipo.setItems(
                FXCollections.observableArrayList(
                        "Superior",
                        "Inferior"
                )
        );

        cmbEstado.setItems(
                FXCollections.observableArrayList(
                        "Ingresada",
                        "En exhibición",
                        "Reservada",
                        "Vendida"
                )
        );

        cmbEstado.setValue("Ingresada");
        cmbEstado.setDisable(true);

        cmbTipo.setOnAction(event -> mostrarCamposEspecificos());

        try {

            List<Proveedor> proveedores =
                    repositorioProveedor.listar();

            cmbProveedor.setItems(
                    FXCollections.observableArrayList(proveedores)
            );

        } catch (SQLException | IllegalArgumentException e) {

            mostrarError(
                    "No se pudieron cargar los proveedores: "
                            + e.getMessage()
            );
        }
    }

    private void mostrarCamposEspecificos() {

        panelEspecifico.getChildren().clear();

        cmbTalla = null;
        cmbManga = null;
        txtCintura = null;
        cmbCorte = null;

        String tipo = cmbTipo.getValue();

        if ("Superior".equals(tipo)) {

            cmbTalla = new ComboBox<>();

            cmbTalla.setItems(
                    FXCollections.observableArrayList(
                            "XS", "S", "M", "L", "XL"
                    )
            );

            cmbManga = new ComboBox<>();

            cmbManga.setItems(
                    FXCollections.observableArrayList(
                            "corta", "larga", "sin mangas"
                    )
            );

            panelEspecifico.add(new Label("Talla:"), 0, 0);
            panelEspecifico.add(cmbTalla, 1, 0);

            panelEspecifico.add(new Label("Manga:"), 0, 1);
            panelEspecifico.add(cmbManga, 1, 1);

        } else if ("Inferior".equals(tipo)) {

            txtCintura = new TextField();
            txtCintura.setPromptText("36 a 52");

            cmbCorte = new ComboBox<>();

            cmbCorte.setItems(
                    FXCollections.observableArrayList(
                            "recto", "slim", "holgado"
                    )
            );

            panelEspecifico.add(
                    new Label("Talla de cintura:"), 0, 0
            );

            panelEspecifico.add(txtCintura, 1, 0);

            panelEspecifico.add(new Label("Corte:"), 0, 1);
            panelEspecifico.add(cmbCorte, 1, 1);
        }
    }

    // El listado llamará a este método cuando se elija Editar.
    public void prepararEdicion(Prenda prenda) {

        prendaEnEdicion = prenda;

        lblTitulo.setText("Editar prenda");

        txtCodigo.setText(prenda.getCodigo());
        txtCodigo.setEditable(false);

        txtNombre.setText(prenda.getNombre());

        txtPrecio.setText(
                String.format(
                        java.util.Locale.ROOT,
                        "%.0f",
                        prenda.getPrecioBase()
                )
        );

        cmbEstado.setDisable(false);
        cmbEstado.setValue(prenda.getEstado());

        for (Proveedor proveedor : cmbProveedor.getItems()) {

            if (proveedor.getRut().equals(
                    prenda.getProveedor().getRut())) {

                cmbProveedor.setValue(proveedor);
                break;
            }
        }

        if (prenda instanceof Superior superior) {

            cmbTipo.setValue("Superior");
            mostrarCamposEspecificos();

            cmbTalla.setValue(superior.getTalla());
            cmbManga.setValue(superior.getManga());

        } else if (prenda instanceof Inferior inferior) {

            cmbTipo.setValue("Inferior");
            mostrarCamposEspecificos();

            txtCintura.setText(
                    String.valueOf(inferior.getTallaCintura())
            );

            cmbCorte.setValue(inferior.getCorte());
        }
    }

    private Prenda leerFormulario() {

        if (cmbProveedor.getValue() == null) {
            throw new IllegalArgumentException(
                    "Seleccione un proveedor. Si no existe, "
                            + "regístrelo primero en Proveedores."
            );
        }

        if (cmbTipo.getValue() == null) {
            throw new IllegalArgumentException(
                    "Seleccione el tipo de prenda."
            );
        }

        String textoPrecio = txtPrecio.getText().trim();

        if (!textoPrecio.matches("[0-9]+")) {
            throw new IllegalArgumentException(
                    "El precio debe tener solo números enteros, "
                            + "sin puntos ni comas."
            );
        }

        double precioBase = Double.parseDouble(textoPrecio);

        // En edición se conserva el código original.
        String codigo = prendaEnEdicion == null
                ? txtCodigo.getText()
                : prendaEnEdicion.getCodigo();

        Prenda prenda;

        if ("Superior".equals(cmbTipo.getValue())) {

            if (cmbTalla == null || cmbTalla.getValue() == null
                    || cmbManga == null || cmbManga.getValue() == null) {

                throw new IllegalArgumentException(
                        "Seleccione la talla y el tipo de manga."
                );
            }

            prenda = new Superior(
                    codigo,
                    txtNombre.getText(),
                    precioBase,
                    cmbProveedor.getValue(),
                    cmbTalla.getValue(),
                    cmbManga.getValue()
            );

        } else if ("Inferior".equals(cmbTipo.getValue())) {

            if (txtCintura == null || cmbCorte == null
                    || cmbCorte.getValue() == null) {

                throw new IllegalArgumentException(
                        "Complete la cintura y seleccione el corte."
                );
            }

            int cintura;

            try {

                cintura = Integer.parseInt(
                        txtCintura.getText().trim()
                );

            } catch (NumberFormatException e) {

                throw new IllegalArgumentException(
                        "La talla de cintura debe ser un número entero."
                );
            }

            prenda = new Inferior(
                    codigo,
                    txtNombre.getText(),
                    precioBase,
                    cmbProveedor.getValue(),
                    cintura,
                    cmbCorte.getValue()
            );

        } else {

            throw new IllegalArgumentException(
                    "El tipo de prenda no es válido."
            );
        }

        if (prendaEnEdicion != null) {
            prenda.setEstado(cmbEstado.getValue());
        }

        return prenda;
    }

    @FXML
    private void guardar() {

        try {

            Prenda prenda = leerFormulario();

            if (prendaEnEdicion == null) {
                repositorioPrenda.registrar(prenda);
            } else {
                repositorioPrenda.actualizar(prenda);
            }

            guardado = true;

            Alert aviso = new Alert(Alert.AlertType.INFORMATION);
            aviso.setTitle("Operación correcta");
            aviso.setHeaderText(null);
            aviso.setContentText("Prenda guardada correctamente.");
            aviso.showAndWait();

            cerrar();

        } catch (IllegalArgumentException e) {

            mostrarError(e.getMessage());

        } catch (SQLException e) {

            if (e.getErrorCode() == 1) {

                mostrarError(
                        "Ya existe una prenda con ese código."
                );

            } else {

                mostrarError(
                        "No se pudo guardar la prenda: "
                                + e.getMessage()
                );
            }
        }
    }

    @FXML
    private void cancelar() {
        cerrar();
    }

    private void cerrar() {

        Stage ventana = (Stage) txtCodigo
                .getScene()
                .getWindow();

        ventana.close();
    }

    public boolean isGuardado() {
        return guardado;
    }

    private void mostrarError(String mensaje) {

        Alert alerta = new Alert(Alert.AlertType.ERROR);
        alerta.setTitle("Error");
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }
    private void cargarProveedores() {
        try {
            List<Proveedor> proveedores = repositorioProveedor.listar();

            ObservableList<Proveedor> datos =
                    FXCollections.observableArrayList(proveedores);

            cmbProveedor.setItems(datos);

        } catch (SQLException e) {
            mostrarError(
                    "No se pudieron cargar los proveedores: " + e.getMessage()
            );
        }
    }
}