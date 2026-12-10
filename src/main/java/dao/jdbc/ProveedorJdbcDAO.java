package dao.jdbc;
import config.ConexionBD;
import model.Proveedor;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import dao.ProveedorDAO;

public class ProveedorJdbcDAO implements ProveedorDAO {

    public List<Proveedor> listar() throws SQLException {

        List<Proveedor> lista = new ArrayList<>();

        String sql = "SELECT rut, nombre, telefono "
                + "FROM proveedor ORDER BY nombre, rut";

        try (
                Connection conexion = ConexionBD.conectar();
                PreparedStatement ps = conexion.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()
        ) {

            while (rs.next()) {

                Proveedor proveedor = new Proveedor(
                        rs.getString("rut"),
                        rs.getString("nombre"),
                        rs.getString("telefono")
                );

                lista.add(proveedor);
            }
        }

        return lista;
    }

    public Proveedor buscarPorRut(String rut) throws SQLException {

        String sql = "SELECT rut, nombre, telefono "
                + "FROM proveedor WHERE rut = ?";

        try (
                Connection conexion = ConexionBD.conectar();
                PreparedStatement ps = conexion.prepareStatement(sql)
        ) {

            ps.setString(1, rut.trim().toUpperCase());

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    return new Proveedor(
                            rs.getString("rut"),
                            rs.getString("nombre"),
                            rs.getString("telefono")
                    );
                }
            }
        }

        return null;
    }

    public void registrar(Proveedor proveedor) throws SQLException {

        String sql = "INSERT INTO proveedor "
                + "(rut, nombre, telefono) VALUES (?, ?, ?)";

        try (
                Connection conexion = ConexionBD.conectar();
                PreparedStatement ps = conexion.prepareStatement(sql)
        ) {

            ps.setString(1, proveedor.getRut());
            ps.setString(2, proveedor.getNombre());
            ps.setString(3, proveedor.getTelefono());

            int filas = ps.executeUpdate();

            if (filas != 1) {
                throw new SQLException(
                        "No se pudo registrar el proveedor."
                );
            }
        }
    }

    public void actualizar(Proveedor proveedor) throws SQLException {

        String sql = "UPDATE proveedor "
                + "SET nombre = ?, telefono = ? WHERE rut = ?";

        try (
                Connection conexion = ConexionBD.conectar();
                PreparedStatement ps = conexion.prepareStatement(sql)
        ) {

            ps.setString(1, proveedor.getNombre());
            ps.setString(2, proveedor.getTelefono());
            ps.setString(3, proveedor.getRut());

            int filas = ps.executeUpdate();

            if (filas != 1) {
                throw new SQLException(
                        "No se encontró el proveedor para actualizar."
                );
            }
        }
    }

    public void eliminar(String rut) throws SQLException {

        String sql = "DELETE FROM proveedor WHERE rut = ?";

        try (
                Connection conexion = ConexionBD.conectar();
                PreparedStatement ps = conexion.prepareStatement(sql)
        ) {

            ps.setString(1, rut.trim().toUpperCase());

            int filas = ps.executeUpdate();

            if (filas != 1) {
                throw new SQLException(
                        "No se encontró el proveedor para eliminar."
                );
            }
        }
    }
}