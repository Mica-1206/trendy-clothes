package dao;
import model.Prenda;
import java.sql.SQLException;
import java.util.List;

public interface PrendaDAO {

    List<Prenda> listar() throws SQLException;
    void registrar(Prenda prenda) throws SQLException;
    void actualizar(Prenda prenda) throws SQLException;
    void eliminar(String codigo) throws SQLException;
}

