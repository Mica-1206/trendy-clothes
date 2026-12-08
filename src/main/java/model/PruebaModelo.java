package model;

public class PruebaModelo {
    public static void main(String[] args) {
        Proveedor proveedor = new Proveedor(
                "12345678-5",
                "Javiera",
                "987009469"
        );
        Superior superior = new Superior(
                "ABC-123",
                "Polera",
                10000,
                proveedor,
                "M",
                "larga"
        );

        Inferior inferior = new Inferior(
                "DEF-456",
                "Pantalón",
                10000,
                proveedor,
                40,
                "slim");

        System.out.println("Precio superior: "
                + superior.calcularPrecioFinal());

        System.out.println("Oferta superior: "
                + superior.calcularPrecioOferta());

        System.out.println("Precio inferior: "
                + inferior.calcularPrecioFinal());

        System.out.println("Oferta inferior: "
                + inferior.calcularPrecioOferta());
    }

}
