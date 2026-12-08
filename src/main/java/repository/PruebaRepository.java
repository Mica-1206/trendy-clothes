package repository;

import model.Proveedor;

import java.sql.SQLException;
import java.util.List;

public class PruebaRepository {

    public static void main(String[] args) {

        try {

            ProveedorJdbcRepository repository =
                    new ProveedorJdbcRepository();

            List<Proveedor> proveedores = repository.listar();

            System.out.println("Consulta realizada correctamente.");
            System.out.println(
                    "Proveedores registrados: " + proveedores.size()
            );

            for (Proveedor proveedor : proveedores) {

                System.out.println(
                        proveedor.getRut() + " | "
                                + proveedor.getNombre() + " | "
                                + proveedor.getTelefono()
                );
            }

        } catch (SQLException | IllegalArgumentException e) {
            System.out.println("No se pudo consultar los proveedores.");
            e.printStackTrace();
        }
    }
}