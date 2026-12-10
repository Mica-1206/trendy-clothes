package repository;
import dao.ProveedorDAO;
import dao.jdbc.ProveedorJdbcDAO;
import model.Proveedor;
import java.sql.SQLException;
import java.util.List;

public class ProveedorJdbcRepository {

    private final ProveedorDAO proveedorDAO;
    public ProveedorJdbcRepository() {
        this.proveedorDAO = new ProveedorJdbcDAO();
    }
    public List<Proveedor> listar() throws SQLException {
        return proveedorDAO.listar();
    }
    public Proveedor buscarPorRut(String rut) throws SQLException {
        return proveedorDAO.buscarPorRut(rut);
    }
    public void registrar(Proveedor proveedor) throws SQLException {
        proveedorDAO.registrar(proveedor);
    }
    public void actualizar(Proveedor proveedor) throws SQLException {
        proveedorDAO.actualizar(proveedor);
    }
    public void eliminar(String rut) throws SQLException {
        proveedorDAO.eliminar(rut);
    }
}