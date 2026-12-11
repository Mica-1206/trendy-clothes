package repository;
import dao.PrendaDAO;
import dao.jdbc.PrendaJdbcDAO;
import model.Prenda;
import java.sql.SQLException;
import java.util.List;

public class PrendaJdbcRepository {
    private final PrendaDAO prendaDAO;
    public PrendaJdbcRepository() {
        this.prendaDAO = new PrendaJdbcDAO();
    }
    public List<Prenda> listar() throws SQLException {
        return prendaDAO.listar();
    }
    public void registrar(Prenda prenda) throws SQLException {
        prendaDAO.registrar(prenda);
    }
    public void actualizar(Prenda prenda) throws SQLException {
        prendaDAO.actualizar(prenda);
    }
    public void eliminar(String codigo) throws SQLException {
        prendaDAO.eliminar(codigo);
    }

    public int contarStockSinVender(List<Prenda> prendas) {

        int cantidad = 0;

        for (Prenda prenda : prendas) {

            String estado = prenda.getEstado();

            if ("Ingresada".equals(estado)
                    || "En exhibición".equals(estado)
                    || "Reservada".equals(estado)) {

                cantidad++;
            }
        }

        return cantidad;
    }

    public int contarStockDisponible(List<Prenda> prendas) {

        int cantidad = 0;

        for (Prenda prenda : prendas) {

            String estado = prenda.getEstado();

            if ("Ingresada".equals(estado)
                    || "En exhibición".equals(estado)) {

                cantidad++;
            }
        }

        return cantidad;
    }
}