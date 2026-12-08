package repository;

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

public class PrendaJdbcRepository {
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
}