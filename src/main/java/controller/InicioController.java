package controller;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import java.io.IOException;

public class InicioController {
    @FXML
    private void mostrarInicio(ActionEvent event){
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