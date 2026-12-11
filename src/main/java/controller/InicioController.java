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
import model.Prenda;
import java.util.List;

public class InicioController {

    @FXML
    private Label lblTotalPrendas;
    @FXML
    private Label lblTotalProveedores;

    @FXML
    private Label lblStockSinVender;

    @FXML
    private Label lblStockDisponible;

    private final PrendaJdbcRepository repositorioPrenda =
            new PrendaJdbcRepository();
    private final ProveedorJdbcRepository repositorioProveedor =
            new ProveedorJdbcRepository();
    @FXML
    public void initialize() {
        try {
            List<Prenda> prendas = repositorioPrenda.listar();
            int totalProveedores = repositorioProveedor.listar().size();
            lblTotalProveedores.setText(String.valueOf(totalProveedores));
            lblStockSinVender.setText(String.valueOf(repositorioPrenda.contarStockSinVender(prendas)));
            lblStockDisponible.setText(String.valueOf(repositorioPrenda.contarStockDisponible(prendas)));
            lblTotalPrendas.setText(String.valueOf(prendas.size()));

        } catch (SQLException | IllegalArgumentException e) {
            lblTotalPrendas.setText("Eror");
            lblTotalProveedores.setText("Error");
            lblStockSinVender.setText("Error");
            lblStockDisponible.setText("Error");

            javafx.scene.control.Alert alerta = new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.ERROR);

            alerta.setTitle("Error");
            alerta.setHeaderText("No se pudo cargar el panel principal");
            alerta.setContentText(e.getMessage());
            alerta.showAndWait();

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

            Stage ventana = (Stage) ((javafx.scene.Node)
                    event.getSource()).getScene().getWindow();

            ventana.setScene(scene);
            ventana.setTitle("Trendy Clothes - Prendas");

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