package controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import model.Proveedor;
import repository.ProveedorJdbcRepository;
import java.sql.SQLException;
import java.util.List;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.event.ActionEvent;
import java.io.IOException;
import java.util.function.Consumer;

public class ProveedorController {
    @FXML
    private TextField txtRut;
    @FXML
    private TextField txtNombre;
    @FXML
    private TextField txtTelefono;
    @FXML
    private TableView<Proveedor> tablaProveedores;
    @FXML
    private TableColumn<Proveedor, String> colRut;
    @FXML
    private TableColumn<Proveedor, String> colNombre;
    @FXML
    private TableColumn<Proveedor, String> colTelefono;
    private final ProveedorJdbcRepository repositorio =
            new ProveedorJdbcRepository();
    @FXML
    public void initialize() {

        colRut.setCellValueFactory(
                new PropertyValueFactory<>("rut"));
        colNombre.setCellValueFactory(
                new PropertyValueFactory<>("nombre"));
        colTelefono.setCellValueFactory(
                new PropertyValueFactory<>("telefono"));
        tablaProveedores.getSelectionModel()
                .selectedItemProperty()
                .addListener((observable, anterior, seleccionado) -> {
                    if (seleccionado != null) {
                        txtRut.setText(seleccionado.getRut());
                        txtNombre.setText(seleccionado.getNombre());
                        txtTelefono.setText(seleccionado.getTelefono());
                        txtRut.setEditable(false);
                    }
                });
        cargarProveedores();
    }
    private void cargarProveedores() {
        try {
            List<Proveedor> proveedores = repositorio.listar();

            ObservableList<Proveedor> datos =
                    FXCollections.observableArrayList(proveedores);
            tablaProveedores.setItems(datos);
        } catch (SQLException e) {
            mostrarMensaje("Error",
                    "No se pudieron cargar los proveedores: "
                            + e.getMessage());
        }
    }
    @FXML
    private void registrar() {
        try {
            String rut = txtRut.getText();
            String nombre = txtNombre.getText();
            String telefono = txtTelefono.getText();

            Proveedor proveedor = new Proveedor(
                    rut,
                    nombre,
                    telefono
            );
            if (repositorio.buscarPorRut(proveedor.getRut()) != null) {
                mostrarMensaje("Advertencia",
                        "Ya existe un proveedor con ese RUT");
                return;
            }
            repositorio.registrar(proveedor);

            if (alRegistrarProveedor != null) {
                alRegistrarProveedor.accept(proveedor);
                Stage ventana = (Stage) txtRut.getScene().getWindow();
                ventana.close();
                return;
            }
            mostrarMensajeExito("Exito", "Proveedor registrado correctamente");
            limpiar();
            cargarProveedores();
        } catch (IllegalArgumentException e) {
            mostrarMensaje("Datos inválidos", e.getMessage());
        } catch (SQLException e) {
            mostrarMensaje("Error de base de datos",
                    "No se pudo registrar el proveedor: "
                            + e.getMessage());
        }
    }
    @FXML
    private void actualizar() {
        try {
            if (txtRut.getText().trim().isEmpty()) {
                mostrarMensaje("Advertencia",
                        "Seleccione un proveedor de la tabla");
                return;
            }
            Proveedor proveedor = new Proveedor(
                    txtRut.getText(),
                    txtNombre.getText(),
                    txtTelefono.getText()
            );

            repositorio.actualizar(proveedor);
            mostrarMensajeExito(
                    "Exito",
                    "Proveedor actualizado correctamente"
            );
            limpiar();
            cargarProveedores();
        } catch (IllegalArgumentException e) {
            mostrarMensaje("Datos invalidos", e.getMessage());
        } catch (SQLException e) {
            mostrarMensaje("Error",
                    "No se pudo actualizar: " + e.getMessage());
        }
    }

    @FXML
    private void eliminar() {
        Proveedor seleccionado = tablaProveedores
                .getSelectionModel()
                .getSelectedItem();
        if (seleccionado == null) {
            mostrarMensaje("Advertencia",
                    "Selecciona un proveedor de la tabla");
            return;
        }
        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar eliminación");
        confirmacion.setHeaderText(null);
        confirmacion.setContentText(
                "Estas seguro de eliminar al proveedor "
                        + seleccionado.getNombre() + "?"
        );

        if (confirmacion.showAndWait().orElse(null)
                != javafx.scene.control.ButtonType.OK) {
            return;
        }
        try {
            repositorio.eliminar(seleccionado.getRut());
            mostrarMensajeExito(
                    "Exito",
                    "Proveedor eliminado correctamente."
            );
            limpiar();
            cargarProveedores();

        } catch (SQLException e) {
            mostrarMensaje("No se pudo eliminar",
                    "El proveedor podria tener prendas asociadas "
                            + "o existir otro problema: " + e.getMessage());
        }
    }
    @FXML
    private void limpiar() {
        txtRut.clear();
        txtNombre.clear();
        txtTelefono.clear();
        txtRut.setEditable(true);
        tablaProveedores.getSelectionModel().clearSelection();
    }
    private void mostrarMensaje(String titulo, String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.ERROR);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }

    private void mostrarMensajeExito(String titulo, String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.INFORMATION);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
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
    private Consumer<Proveedor> alRegistrarProveedor;

    public void setAlRegistrarProveedor(Consumer<Proveedor> callback) {
        this.alRegistrarProveedor = callback;
    }
}
