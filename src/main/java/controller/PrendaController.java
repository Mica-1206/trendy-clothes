package controller;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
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

public class PrendaController {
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
    private ComboBox<Proveedor> cmbProveedor;
    private ComboBox<String> cmbCorte;
    @FXML
    private GridPane panelEspecifico;
    private final ProveedorJdbcRepository repositorioProveedor =
            new ProveedorJdbcRepository();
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
}
