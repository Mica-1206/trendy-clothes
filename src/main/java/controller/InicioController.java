package controller;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import java.io.IOException;
import javafx.scene.control.Label;
import repository.PrendaJdbcRepository;
import repository.ProveedorJdbcRepository;
import java.sql.SQLException;

public class InicioController {

    @FXML
    private Label lblTotalPrendas;
    @FXML
    private Label lblTotalProveedores;
    private final PrendaJdbcRepository repositorioPrenda =
            new PrendaJdbcRepository();
    private final ProveedorJdbcRepository repositorioProveedor =
            new ProveedorJdbcRepository();
    @FXML
    public void initialize() {
        try {
            int totalPrendas = repositorioPrenda.listar().size();
            int totalProveedores = repositorioProveedor.listar().size();
            lblTotalPrendas.setText(String.valueOf(totalPrendas));
            lblTotalProveedores.setText(String.valueOf(totalProveedores));
        } catch (SQLException e) {
            e.printStackTrace();
            lblTotalPrendas.setText("Error");
            lblTotalProveedores.setText("Error");
        }
    }
    @FXML
    private void mostrarInicio(ActionEvent event) {
        System.out.println("Seleccionaste inicio");
    }
    @FXML
    private void mostrarPrendas(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/view/Prenda.fxml")
            );
            Scene scene = new Scene(loader.load());
            Stage ventana = (Stage) ((javafx.scene.Node) event.getSource())
                    .getScene().getWindow();
            ventana.setScene(scene);
            ventana.setTitle("Trendy Clothes--Prendas");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    @FXML
    private void mostrarProveedores(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/view/Proveedor.fxml")
            );
            Scene scene = new Scene(loader.load());
            Stage ventana = (Stage) ((javafx.scene.Node)
                    event.getSource()).getScene().getWindow();
            ventana.setScene(scene);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    @FXML
    private void salir() {
        javafx.application.Platform.exit();
    }
}