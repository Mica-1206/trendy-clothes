package controller;

import javafx.beans.property.ReadOnlyDoubleWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Modality;
import javafx.stage.Stage;
import model.Prenda;
import model.Promocionable;
import model.Superior;
import repository.PrendaJdbcRepository;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import java.util.Locale;

public class PrendaController {
    private ObservableList<Prenda> listaPrendas;
    private FilteredList<Prenda> prendasFiltradas;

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
    public void initialize() {

        configurarTabla();
        cmbFiltroTipo.setItems(
                FXCollections.observableArrayList(
                        "Todos",
                        "Superior",
                        "Inferior"
                )
        );
        cmbFiltroTipo.setValue("Todos");
        txtBuscar.textProperty().addListener(
                (observable, anterior, nuevo) -> {
                    filtrarPrendas(nuevo);
                }
        );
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
    private final PrendaJdbcRepository repositorioPrenda = new PrendaJdbcRepository();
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
    private void abrirFormularioRegistrar() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/view/FormularioPrenda.fxml")
            );
            Scene escena = new Scene(loader.load());
            Stage ventana = new Stage();
            ventana.setTitle("Registrar prenda");
            ventana.initModality(Modality.APPLICATION_MODAL);
            ventana.setScene(escena);
            ventana.showAndWait();

            FormularioPrendaController controlador =
                    loader.getController();
            if (controlador.isGuardado()) {
                cargarPrendas();
            }
        } catch (IOException e) {
            Alert alerta = new Alert(Alert.AlertType.ERROR);
            alerta.setTitle("Error");
            alerta.setHeaderText(null);
            alerta.setContentText(
                    "No se pudo abrir el formulario: " + e.getMessage()
            );
            alerta.showAndWait();
        }
    }

    @FXML
    private void abrirFormularioEditar() {

        Prenda seleccionada = tablaPrendas.getSelectionModel()
                .getSelectedItem();
        if (seleccionada == null) {
            Alert alerta = new Alert(Alert.AlertType.WARNING);
            alerta.setTitle("Editar prenda");
            alerta.setHeaderText(null);
            alerta.setContentText("Seleccione una prenda de la tabla");
            alerta.showAndWait();
            return;
        }
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/view/FormularioPrenda.fxml")
            );
            Scene escena = new Scene(loader.load());
            FormularioPrendaController controlador = loader.getController();
            controlador.prepararEdicion(seleccionada);
            Stage ventana = new Stage();
            ventana.setTitle("Editar prenda");
            ventana.initModality(Modality.APPLICATION_MODAL);
            ventana.setScene(escena);
            ventana.showAndWait();

            if (controlador.isGuardado()) {
                cargarPrendas();
            }
        } catch (IOException e) {
            Alert alerta = new Alert(Alert.AlertType.ERROR);
            alerta.setTitle("Error");
            alerta.setHeaderText(null);
            alerta.setContentText(
                    "No se pudo abrir el formulario" + e.getMessage()
            );
            alerta.showAndWait();
        }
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

            tablaPrendas.getSelectionModel().clearSelection();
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


}
