package model;

public class Superior extends Prenda implements Promocionable {
    private String talla;
    private String manga;

    public Superior(String codigo, String nombre, double precioBase, Proveedor proveedor, String talla, String manga) {

        super(codigo, nombre, precioBase, proveedor);

        setTalla(talla);
        setManga(manga);
    }

    @Override
    public double calcularPrecioOferta() {
        double precioFinal = calcularPrecioFinal();
        double precioOferta = precioFinal * 0.90;
        return Math.round(precioOferta);
    }
    public String getTalla(){
        return talla;
    }
    public void setTalla(String talla) {
        if(talla == null || !talla.trim().toUpperCase().matches("XS|S|M|L|XL")){
            throw new IllegalArgumentException(
                    "La talla debe ser XS, S, M, L o XL."
            );
        }
        this.talla = talla.trim().toUpperCase();
    }
    public String getManga() {
        return manga;
    }
    public void setManga(String manga) {
        if (manga == null || !manga.trim().toLowerCase().matches("corta|larga|sin mangas")) {
            throw new IllegalArgumentException(
                    "La manga debe ser corta, larga o sin mangas"
            );
        }

        this.manga = manga.trim().toLowerCase();
    }

    @Override
    public double calcularPrecioFinal(){
        double precioFinal = getPrecioBase();
        if(manga.equals("larga")){
            precioFinal += 3000;
        }
        return precioFinal;
    }
}

