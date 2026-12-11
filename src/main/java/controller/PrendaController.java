package controller;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.event.ActionEvent;
import java.io.IOException;
import javafx.scene.control.TableView;
import javafx.scene.control.TableColumn;
import model.Prenda;
import model.Proveedor;
import repository.ProveedorJdbcRepository;
import java.sql.SQLException;
import java.util.List;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.beans.property.ReadOnlyDoubleWrapper;
import model.Superior;
import repository.PrendaJdbcRepository;
import model.Inferior;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import java.util.Locale;
import model.Promocionable;
import javafx.stage.Modality;

public class PrendaController {
    private ObservableList<Prenda> listaPrendas;
    private FilteredList<Prenda> prendasFiltradas;
    @FXML
    private ComboBox<String> cmbTipo;
    private ComboBox<String> cmbTalla;
    private ComboBox<String> cmbManga;
    private TextField txtCintura;
    @FXML
    private TextField txtCodigo;
    @FXML
    private TextField txtNombre;
    @FXML
    private TextField txtPrecio;
    @FXML
    private TextField txtBuscar;
    @FXML
    private ComboBox<String> cmbFiltroTipo;
    @FXML
    private TableView<Prenda> tablaPrendas;
    @FXML
    private TableColumn<Prenda, String> colCodigo;
    @FXML
    private TableColumn<Prenda, String> colNombre;
    @FXML
    private TableColumn<Prenda, String> colTipo;
    @FXML
    private TableColumn<Prenda, String> colProveedor;
    @FXML
    private TableColumn<Prenda, String> colEstado;

    @FXML
    private TableColumn<Prenda, Number> colPrecio;
    @FXML
    private TableColumn<Prenda, Number> colPrecioOferta;
    @FXML
    private ComboBox<Proveedor> cmbProveedor;
    private ComboBox<String> cmbCorte;
    @FXML
    private GridPane panelEspecifico;
    private final ProveedorJdbcRepository repositorioProveedor =
            new ProveedorJdbcRepository();

    private final PrendaJdbcRepository repositorioPrenda =
            new PrendaJdbcRepository();

    @FXML
    private ComboBox<String> cmbEstado;

    @FXML
    public void initialize() {
        cmbTipo.setItems(
                FXCollections.observableArrayList(
                        "Superior",
                        "Inferior"
                )
        );
        cmbTipo.setOnAction(event -> mostrarCamposEspecificos());
        cargarProveedores();
        configurarTabla();

        cmbEstado.setItems(
                FXCollections.observableArrayList(
                        "Ingresada",
                        "En exhibición",
                        "Reservada",
                        "Vendida"
                )
        );

        cmbEstado.setValue("Ingresada");

        tablaPrendas.getSelectionModel()
                .selectedItemProperty()
                .addListener((observable, anterior, seleccionada) -> {
                    if (seleccionada != null) {
                        mostrarPrendaSeleccionada(seleccionada);
                    }
                });
        cmbFiltroTipo.setItems(
                FXCollections.observableArrayList(
                        "Todos",
                        "Superior",
                        "Inferior"
                )
        );
        cmbFiltroTipo.setValue("Todos");
        txtBuscar.textProperty().addListener((observable, anterior, nuevo) -> {
            filtrarPrendas(nuevo);
        });
        cmbFiltroTipo.setOnAction(event -> {
            filtrarPrendas(txtBuscar.getText());
        });

        cargarPrendas();

    }

    private void filtrarPrendas(String texto) {
        filtrarPrendas(texto, cmbFiltroTipo.getValue());
    }
    private void filtrarPrendas(String texto, String tipoSeleccionado) {

        if (prendasFiltradas == null) {
            return;
        }
        String filtro = texto == null
                ? ""
                : texto.trim().toLowerCase(Locale.ROOT);
        prendasFiltradas.setPredicate(prenda -> {

            String tipo = prenda instanceof Superior
                    ? "superior"
                    : "inferior";
            boolean coincideTexto =
                    String.valueOf(prenda.getCodigo()).toLowerCase(Locale.ROOT).contains(filtro)
                            || String.valueOf(prenda.getNombre()).toLowerCase(Locale.ROOT).contains(filtro)
                            || tipo.contains(filtro)
                            || String.valueOf(prenda.getProveedor().getNombre()).toLowerCase(Locale.ROOT).contains(filtro)
                            || String.valueOf(prenda.getEstado()).toLowerCase(Locale.ROOT).contains(filtro);
            boolean coincideTipo =
                    tipoSeleccionado == null
                            || tipoSeleccionado.equals("Todos")
                            || tipo.equals(tipoSeleccionado.toLowerCase(Locale.ROOT));
            return coincideTexto && coincideTipo;
        });
    }

    private void configurarTabla() {
        colCodigo.setCellValueFactory(
                dato -> new ReadOnlyStringWrapper(
                        dato.getValue().getCodigo()
                )
        );
        colNombre.setCellValueFactory(
                dato -> new ReadOnlyStringWrapper(
                        dato.getValue().getNombre()
                )
        );
        colTipo.setCellValueFactory(
                dato -> new ReadOnlyStringWrapper(
                        dato.getValue() instanceof Superior
                                ? "Superior" : "Inferior"
                )
        );
        colProveedor.setCellValueFactory(
                dato -> new ReadOnlyStringWrapper(
                        dato.getValue().getProveedor().getNombre()
                )
        );
        colEstado.setCellValueFactory(
                dato -> new ReadOnlyStringWrapper(
                        dato.getValue().getEstado()
                )
        );
        colPrecio.setCellValueFactory(
                dato -> new ReadOnlyDoubleWrapper(
                        dato.getValue().calcularPrecioFinal()
                )
        );
        colPrecioOferta.setCellValueFactory(
                dato -> {
                    Prenda prenda = dato.getValue();
                    if (prenda instanceof Promocionable) {
                        return new ReadOnlyDoubleWrapper(
                                ((Promocionable) prenda).calcularPrecioOferta()
                        );
                    }
                    return new ReadOnlyDoubleWrapper(0);
                }
        );
    }

    private void mostrarCamposEspecificos() {
        panelEspecifico.getChildren().clear();
        cmbTalla = null;
        cmbManga = null;
        txtCintura = null;
        cmbCorte = null;
        String tipo = cmbTipo.getValue();
        if (tipo == null) {
            return;
        }
        if (tipo.equals("Superior")) {
            mostrarCamposSuperior();
        } else if (tipo.equals("Inferior")) {
            mostrarCamposInferior();
        }
    }

    private void mostrarCamposSuperior() {
        Label lblTalla = new Label("Talla:");
        cmbTalla = new ComboBox<>();
        cmbTalla.setItems(FXCollections.observableArrayList(
                "XS", "S", "M", "L", "XL"
        ));
        Label lblManga = new Label("Tipo de manga:");
        cmbManga = new ComboBox<>();
        cmbManga.setItems(FXCollections.observableArrayList(
                "corta", "larga", "sin mangas"
        ));
        panelEspecifico.add(lblTalla, 0, 0);
        panelEspecifico.add(cmbTalla, 1, 0);
        panelEspecifico.add(lblManga, 0, 1);
        panelEspecifico.add(cmbManga, 1, 1);
    }

    private void mostrarCamposInferior() {
        Label lblCintura = new Label("Talla de cintura:");
        txtCintura = new TextField();
        txtCintura.setPromptText("36 a 52");
        Label lblCorte = new Label("Tipo de corte:");
        cmbCorte = new ComboBox<>();
        cmbCorte.setItems(FXCollections.observableArrayList(
                "recto", "slim", "holgado"
        ));
        panelEspecifico.add(lblCintura, 0, 0);
        panelEspecifico.add(txtCintura, 1, 0);
        panelEspecifico.add(lblCorte, 0, 1);
        panelEspecifico.add(cmbCorte, 1, 1);
    }

    @FXML
    private void volverInicio(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/view/Inicio.fxml")
            );
            Scene scene = new Scene(loader.load());
            Stage ventana = (Stage) ((javafx.scene.Node) event.getSource())
                    .getScene().getWindow();
            ventana.setScene(scene);
            ventana.setTitle("Trendy Clothes");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    private void cargarProveedores() {
        try {
            List<Proveedor> proveedores = repositorioProveedor.listar();
            cmbProveedor.setItems(
                    FXCollections.observableArrayList(proveedores)
            );
        } catch (SQLException e) {
            mostrarError("No se pudieron cargar los proveedores: "
                    + e.getMessage());
        }
    }

    private void mostrarError(String mensaje) {

        javafx.scene.control.Alert alerta =
                new javafx.scene.control.Alert(
                        javafx.scene.control.Alert.AlertType.ERROR
                );

        alerta.setTitle("Error");
        alerta.setHeaderText("Problema al cargar información");
        alerta.setContentText(mensaje);
        alerta.showAndWait();

    }

    private void cargarPrendas() {
        try {
            List<Prenda> prendas = repositorioPrenda.listar();
            System.out.println("Prendas encontradas: " + prendas.size());
            System.out.println("Tabla conectada: " + tablaPrendas);

            listaPrendas = FXCollections.observableArrayList(prendas);
            prendasFiltradas = new FilteredList<>(listaPrendas, p -> true);
            tablaPrendas.setItems(prendasFiltradas);
            filtrarPrendas(txtBuscar.getText());

            System.out.println("Columnas: " + tablaPrendas.getColumns().size());
            System.out.println("Ancho tabla: " + tablaPrendas.getWidth());
            System.out.println("Alto tabla: " + tablaPrendas.getHeight());
            System.out.println("Filas en tabla: " + tablaPrendas.getItems().size());}
        catch (SQLException | IllegalArgumentException e) {
            mostrarError("No se pudieron cargar los prendas: " + e.getMessage());
        }
    }

    @FXML
    private void registrar() {

        try {

            if (cmbProveedor.getValue() == null) {
                throw new IllegalArgumentException(
                        "Seleccione un proveedor."
                );
            }

            if (cmbTipo.getValue() == null) {
                throw new IllegalArgumentException(
                        "Seleccione el tipo de prenda."
                );
            }

            String codigo = txtCodigo.getText();
            String nombre = txtNombre.getText();

            double precioBase;

            try {
                precioBase = Double.parseDouble(
                        txtPrecio.getText().trim()
                );
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException(
                        "Ingrese el precio sin puntos ni comas. Ejemplo: 10000."
                );
            }

            Proveedor proveedor = cmbProveedor.getValue();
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
                        nombre,
                        precioBase,
                        proveedor,
                        cmbTalla.getValue(),
                        cmbManga.getValue()
                );

            } else if ("Inferior".equals(cmbTipo.getValue())) {

                if (txtCintura == null
                        || cmbCorte == null
                        || cmbCorte.getValue() == null) {

                    throw new IllegalArgumentException(
                            "Complete la talla de cintura y seleccione el corte."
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
                        nombre,
                        precioBase,
                        proveedor,
                        cintura,
                        cmbCorte.getValue()
                );

            } else {
                throw new IllegalArgumentException(
                        "El tipo de prenda no es válido."
                );
            }

            repositorioPrenda.registrar(prenda);

            javafx.scene.control.Alert alerta =
                    new javafx.scene.control.Alert(
                            javafx.scene.control.Alert.AlertType.INFORMATION
                    );

            alerta.setTitle("Registro correcto");
            alerta.setHeaderText(null);
            alerta.setContentText("Prenda registrada correctamente.");
            alerta.showAndWait();

            limpiarFormulario();
            cargarPrendas();

        } catch (IllegalArgumentException e) {

            mostrarError(e.getMessage());

        } catch (SQLException e) {

            if (e.getErrorCode() == 1) {
                mostrarError("Ya existe una prenda con ese código.");
            } else {
                mostrarError(
                        "No se pudo registrar la prenda: "
                                + e.getMessage()
                );
            }
        }
    }

    @FXML
    private void limpiarFormulario() {

        txtCodigo.clear();
        txtNombre.clear();
        txtPrecio.clear();

        cmbProveedor.getSelectionModel().clearSelection();
        cmbTipo.getSelectionModel().clearSelection();

        panelEspecifico.getChildren().clear();

        cmbTalla = null;
        cmbManga = null;
        txtCintura = null;
        cmbCorte = null;

        tablaPrendas.getSelectionModel().clearSelection();

        txtCodigo.setEditable(true);
        cmbEstado.setValue("Ingresada");
        txtCodigo.requestFocus();
    }

    @FXML
    private void eliminar() {

        Prenda seleccionada = tablaPrendas
                .getSelectionModel()
                .getSelectedItem();

        if (seleccionada == null) {
            mostrarError("Seleccione una prenda de la tabla.");
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);

        confirmacion.setTitle("Confirmar eliminación");
        confirmacion.setHeaderText(null);
        confirmacion.setContentText(
                "¿Desea eliminar la prenda "
                        + seleccionada.getCodigo()
                        + " — " + seleccionada.getNombre() + "?"
        );

        if (confirmacion.showAndWait().orElse(ButtonType.CANCEL)
                != ButtonType.OK) {
            return;
        }

        try {

            repositorioPrenda.eliminar(seleccionada.getCodigo());

            limpiarFormulario();
            cargarPrendas();

            Alert aviso = new Alert(Alert.AlertType.INFORMATION);
            aviso.setTitle("Eliminación correcta");
            aviso.setHeaderText(null);
            aviso.setContentText("Prenda eliminada correctamente.");
            aviso.showAndWait();

        } catch (SQLException e) {
            mostrarError(
                    "No se pudo eliminar la prenda: "
                            + e.getMessage()
            );
        }
    }

    private void mostrarPrendaSeleccionada(Prenda prenda) {

        txtCodigo.setText(prenda.getCodigo());
        txtCodigo.setEditable(false);

        txtNombre.setText(prenda.getNombre());
        txtPrecio.setText(
                String.format(java.util.Locale.ROOT,
                        "%.0f", prenda.getPrecioBase())
        );

        cmbEstado.setValue(prenda.getEstado());

        cmbProveedor.getSelectionModel().clearSelection();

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

    @FXML
    private void actualizar() {

        Prenda seleccionada = tablaPrendas
                .getSelectionModel()
                .getSelectedItem();

        if (seleccionada == null) {
            mostrarError("Seleccione una prenda de la tabla.");
            return;
        }

        try {

            if (cmbProveedor.getValue() == null) {
                throw new IllegalArgumentException(
                        "Seleccione un proveedor."
                );
            }

            if (cmbTipo.getValue() == null) {
                throw new IllegalArgumentException(
                        "Seleccione el tipo de prenda."
                );
            }

            if (cmbEstado.getValue() == null) {
                throw new IllegalArgumentException(
                        "Seleccione el estado."
                );
            }

            double precioBase;

            try {
                precioBase = Double.parseDouble(
                        txtPrecio.getText().trim()
                );
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException(
                        "Ingrese el precio sin puntos ni comas. Ejemplo: 10000."
                );
            }

            // Usamos el código del registro seleccionado: no se modifica.
            String codigo = seleccionada.getCodigo();
            String nombre = txtNombre.getText();
            Proveedor proveedor = cmbProveedor.getValue();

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
                        nombre,
                        precioBase,
                        proveedor,
                        cmbTalla.getValue(),
                        cmbManga.getValue()
                );

            } else if ("Inferior".equals(cmbTipo.getValue())) {

                if (txtCintura == null
                        || cmbCorte == null
                        || cmbCorte.getValue() == null) {

                    throw new IllegalArgumentException(
                            "Complete la talla de cintura y seleccione el corte."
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
                        nombre,
                        precioBase,
                        proveedor,
                        cintura,
                        cmbCorte.getValue()
                );

            } else {
                throw new IllegalArgumentException(
                        "El tipo de prenda no es válido."
                );
            }

            prenda.setEstado(cmbEstado.getValue());

            repositorioPrenda.actualizar(prenda);

            limpiarFormulario();
            cargarPrendas();

            Alert aviso = new Alert(Alert.AlertType.INFORMATION);
            aviso.setTitle("Actualización correcta");
            aviso.setHeaderText(null);
            aviso.setContentText("Prenda actualizada correctamente.");
            aviso.showAndWait();

        } catch (IllegalArgumentException e) {

            mostrarError(e.getMessage());

        } catch (SQLException e) {

            mostrarError(
                    "No se pudo actualizar la prenda: "
                            + e.getMessage()
            );
        }
    }

}
