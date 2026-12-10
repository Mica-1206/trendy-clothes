package dao;

import model.Proveedor;
import java.sql.SQLException;
import java.util.List;
public interface ProveedorDAO {

    List<Proveedor> listar() throws SQLException;
    Proveedor buscarPorRut(String rut) throws SQLException;
    void registrar(Proveedor proveedor) throws SQLException;
    void actualizar(Proveedor proveedor) throws SQLException;
    void eliminar(String rut) throws SQLException;
}

