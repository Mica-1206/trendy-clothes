package config;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class PruebaConexion {

    public static void main(String[] args) {

        String sql = "SELECT COUNT(*) FROM prenda";

        try (
                Connection conexion = ConexionBD.conectar();
                PreparedStatement sentencia = conexion.prepareStatement(sql);
                ResultSet resultado = sentencia.executeQuery()
        ) {

            if (resultado.next()) {
                System.out.println("Conexión correcta con Oracle.");
                System.out.println(
                        "Prendas registradas: " + resultado.getInt(1)
                );
            }

        } catch (SQLException e) {
            System.out.println("No se pudo completar la prueba.");
            e.printStackTrace();
        }
    }
}