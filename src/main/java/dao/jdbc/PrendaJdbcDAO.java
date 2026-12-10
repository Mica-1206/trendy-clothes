package dao.jdbc;
import config.ConexionBD;
import model.Prenda;
import model.Proveedor;
import model.Superior;
import model.Inferior;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import dao.PrendaDAO;

public class PrendaJdbcDAO implements PrendaDAO {
    public List<Prenda> listar() throws SQLException {
        List<Prenda> lista = new ArrayList<>();
        String sql = """
                SELECT
                    p.codigo,
                    p.nombre,
                    p.precio_base,
                    p.estado,
                    p.tipo,
                    pr.rut AS proveedor_rut,
                    pr.nombre AS nombre_proveedor,
                    pr.telefono AS telefono_proveedor,
                    ps.talla,
                    ps.manga,
                    pi.talla_cintura,
                    pi.corte
                FROM prenda p
                JOIN proveedor pr ON p.proveedor_rut = pr.rut
                LEFT JOIN prenda_superior ps ON p.codigo = ps.codigo
                LEFT JOIN prenda_inferior pi ON p.codigo = pi.codigo
                ORDER BY p.codigo
                """;
        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement sentencia = conexion.prepareStatement(sql);
             ResultSet resultado = sentencia.executeQuery()) {
            while (resultado.next()) {
                String codigo = resultado.getString("codigo");
                String nombre = resultado.getString("nombre");
                double precioBase = resultado.getDouble("precio_base");
                String estado = resultado.getString("estado");
                String tipo = resultado.getString("tipo");

                Proveedor proveedor = new Proveedor(
                        resultado.getString("proveedor_rut"),
                        resultado.getString("nombre_proveedor"),
                        resultado.getString("telefono_proveedor")
                );
                Prenda prenda;
                if (tipo.equalsIgnoreCase("SUPERIOR")) {
                    String talla = resultado.getString("talla");
                    String manga = resultado.getString("manga");
                    if (talla == null || manga == null) {
                        throw new SQLException("La prenda superior " + codigo +
                                " no tiene sus datos específicos registrados.");
                    }
                    prenda = new Superior(
                            codigo, nombre, precioBase, proveedor, talla, manga
                    );
                } else if (tipo.equalsIgnoreCase("INFERIOR")) {
                    int tallaCintura = resultado.getInt("talla_cintura");
                    boolean tallaNula = resultado.wasNull();
                    String corte = resultado.getString("corte");
                    if (tallaNula || corte == null) {
                        throw new SQLException("La prenda inferior " + codigo +
                                " no tiene sus datos específicos registrados.");
                    }
                    prenda = new Inferior(
                            codigo, nombre, precioBase, proveedor, tallaCintura, corte
                    );
                } else {
                    throw new SQLException("Tipo de prenda desconocido: " + tipo);
                }
                prenda.setEstado(estado);
                lista.add(prenda);
            }
            return lista;
        }
    }

    public void registrar(Prenda prenda) throws SQLException {

        if (!(prenda instanceof Superior)
                && !(prenda instanceof Inferior)) {
            throw new IllegalArgumentException(
                    "El tipo de prenda no es válido."
            );
        }

        try (Connection conexion = ConexionBD.conectar()) {

            conexion.setAutoCommit(false);

            try {

                // Bloqueamos el proveedor mientras comprobamos su cupo.
                String sqlProveedor =
                        "SELECT rut FROM proveedor WHERE rut = ? FOR UPDATE";

                try (PreparedStatement sentencia =
                             conexion.prepareStatement(sqlProveedor)) {

                    sentencia.setString(
                            1, prenda.getProveedor().getRut()
                    );

                    try (ResultSet resultado = sentencia.executeQuery()) {
                        if (!resultado.next()) {
                            throw new IllegalArgumentException(
                                    "Primero debe registrar el proveedor."
                            );
                        }
                    }
                }

                // R2: máximo cinco prendas por proveedor, incluidas las vendidas.
                String sqlCantidad =
                        "SELECT COUNT(*) FROM prenda WHERE proveedor_rut = ?";

                try (PreparedStatement sentencia =
                             conexion.prepareStatement(sqlCantidad)) {

                    sentencia.setString(
                            1, prenda.getProveedor().getRut()
                    );

                    try (ResultSet resultado = sentencia.executeQuery()) {
                        resultado.next();

                        if (resultado.getInt(1) >= 5) {
                            throw new IllegalArgumentException(
                                    "El proveedor ya tiene cinco prendas registradas."
                            );
                        }
                    }
                }

                String tipo = prenda instanceof Superior
                        ? "SUPERIOR" : "INFERIOR";

                String sqlPrenda =
                        "INSERT INTO prenda "
                                + "(codigo, nombre, precio_base, estado, "
                                + "tipo, proveedor_rut) "
                                + "VALUES (?, ?, ?, ?, ?, ?)";

                try (PreparedStatement sentencia =
                             conexion.prepareStatement(sqlPrenda)) {

                    sentencia.setString(1, prenda.getCodigo());
                    sentencia.setString(2, prenda.getNombre());
                    sentencia.setDouble(3, prenda.getPrecioBase());
                    sentencia.setString(4, "Ingresada");
                    sentencia.setString(5, tipo);
                    sentencia.setString(
                            6, prenda.getProveedor().getRut()
                    );

                    if (sentencia.executeUpdate() != 1) {
                        throw new SQLException(
                                "No se pudo registrar la prenda."
                        );
                    }
                }

                if (prenda instanceof Superior superior) {

                    String sqlSuperior =
                            "INSERT INTO prenda_superior "
                                    + "(codigo, talla, manga) VALUES (?, ?, ?)";

                    try (PreparedStatement sentencia =
                                 conexion.prepareStatement(sqlSuperior)) {

                        sentencia.setString(1, superior.getCodigo());
                        sentencia.setString(2, superior.getTalla());
                        sentencia.setString(3, superior.getManga());

                        if (sentencia.executeUpdate() != 1) {
                            throw new SQLException(
                                    "No se pudieron guardar los datos de la prenda superior."
                            );
                        }
                    }

                } else if (prenda instanceof Inferior inferior) {

                    String sqlInferior =
                            "INSERT INTO prenda_inferior "
                                    + "(codigo, talla_cintura, corte) "
                                    + "VALUES (?, ?, ?)";

                    try (PreparedStatement sentencia =
                                 conexion.prepareStatement(sqlInferior)) {

                        sentencia.setString(1, inferior.getCodigo());
                        sentencia.setInt(2, inferior.getTallaCintura());
                        sentencia.setString(3, inferior.getCorte());

                        if (sentencia.executeUpdate() != 1) {
                            throw new SQLException(
                                    "No se pudieron guardar los datos de la prenda inferior."
                            );
                        }
                    }
                }

                conexion.commit();

            } catch (SQLException | RuntimeException e) {

                try {
                    conexion.rollback();
                } catch (SQLException errorRollback) {
                    e.addSuppressed(errorRollback);
                }

                throw e;
            }
        }
    }
    public void eliminar(String codigo) throws SQLException {

        String sql = "DELETE FROM prenda WHERE codigo = ?";

        try (
                Connection conexion = ConexionBD.conectar();
                PreparedStatement sentencia = conexion.prepareStatement(sql)
        ) {

            sentencia.setString(1, codigo);

            if (sentencia.executeUpdate() != 1) {
                throw new SQLException(
                        "No se encontró la prenda para eliminar."
                );
            }
        }
    }

    public void actualizar(Prenda prenda) throws SQLException {

        if (!(prenda instanceof Superior)
                && !(prenda instanceof Inferior)) {
            throw new IllegalArgumentException(
                    "El tipo de prenda no es válido."
            );
        }

        try (Connection conexion = ConexionBD.conectar()) {

            conexion.setAutoCommit(false);

            try {

                String sqlProveedor =
                        "SELECT rut FROM proveedor WHERE rut = ? FOR UPDATE";

                try (PreparedStatement sentencia =
                             conexion.prepareStatement(sqlProveedor)) {

                    sentencia.setString(
                            1, prenda.getProveedor().getRut()
                    );

                    try (ResultSet resultado = sentencia.executeQuery()) {

                        if (!resultado.next()) {
                            throw new IllegalArgumentException(
                                    "El proveedor no está registrado."
                            );
                        }
                    }
                }

                // Excluimos esta prenda para que no se cuente a sí misma.
                String sqlCantidad =
                        "SELECT COUNT(*) FROM prenda "
                                + "WHERE proveedor_rut = ? AND codigo <> ?";

                try (PreparedStatement sentencia =
                             conexion.prepareStatement(sqlCantidad)) {

                    sentencia.setString(
                            1, prenda.getProveedor().getRut()
                    );
                    sentencia.setString(2, prenda.getCodigo());

                    try (ResultSet resultado = sentencia.executeQuery()) {

                        resultado.next();

                        if (resultado.getInt(1) >= 5) {
                            throw new IllegalArgumentException(
                                    "El proveedor ya tiene cinco prendas registradas."
                            );
                        }
                    }
                }

                String tipo = prenda instanceof Superior
                        ? "SUPERIOR" : "INFERIOR";

                String sqlActualizar =
                        "UPDATE prenda SET nombre = ?, precio_base = ?, "
                                + "estado = ?, tipo = ?, proveedor_rut = ? "
                                + "WHERE codigo = ?";

                try (PreparedStatement sentencia =
                             conexion.prepareStatement(sqlActualizar)) {

                    sentencia.setString(1, prenda.getNombre());
                    sentencia.setDouble(2, prenda.getPrecioBase());
                    sentencia.setString(3, prenda.getEstado());
                    sentencia.setString(4, tipo);
                    sentencia.setString(
                            5, prenda.getProveedor().getRut()
                    );
                    sentencia.setString(6, prenda.getCodigo());

                    if (sentencia.executeUpdate() != 1) {
                        throw new SQLException(
                                "No se encontró la prenda para actualizar."
                        );
                    }
                }

                // Quitamos las características anteriores para permitir
                // cambiar también entre Superior e Inferior.
                try (PreparedStatement sentencia =
                             conexion.prepareStatement(
                                     "DELETE FROM prenda_superior WHERE codigo = ?"
                             )) {

                    sentencia.setString(1, prenda.getCodigo());
                    sentencia.executeUpdate();
                }

                try (PreparedStatement sentencia =
                             conexion.prepareStatement(
                                     "DELETE FROM prenda_inferior WHERE codigo = ?"
                             )) {

                    sentencia.setString(1, prenda.getCodigo());
                    sentencia.executeUpdate();
                }

                if (prenda instanceof Superior superior) {

                    String sql =
                            "INSERT INTO prenda_superior "
                                    + "(codigo, talla, manga) VALUES (?, ?, ?)";

                    try (PreparedStatement sentencia =
                                 conexion.prepareStatement(sql)) {

                        sentencia.setString(1, superior.getCodigo());
                        sentencia.setString(2, superior.getTalla());
                        sentencia.setString(3, superior.getManga());

                        if (sentencia.executeUpdate() != 1) {
                            throw new SQLException(
                                    "No se pudieron actualizar las características."
                            );
                        }
                    }

                } else if (prenda instanceof Inferior inferior) {

                    String sql =
                            "INSERT INTO prenda_inferior "
                                    + "(codigo, talla_cintura, corte) VALUES (?, ?, ?)";

                    try (PreparedStatement sentencia =
                                 conexion.prepareStatement(sql)) {

                        sentencia.setString(1, inferior.getCodigo());
                        sentencia.setInt(2, inferior.getTallaCintura());
                        sentencia.setString(3, inferior.getCorte());

                        if (sentencia.executeUpdate() != 1) {
                            throw new SQLException(
                                    "No se pudieron actualizar las características."
                            );
                        }
                    }
                }

                conexion.commit();

            } catch (SQLException | RuntimeException e) {

                try {
                    conexion.rollback();
                } catch (SQLException errorRollback) {
                    e.addSuppressed(errorRollback);
                }

                throw e;
            }
        }
    }
}
