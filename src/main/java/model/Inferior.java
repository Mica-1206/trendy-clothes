package model;

public class Inferior extends Prenda implements Promocionable {

    private int tallaCintura;
    private String corte;
    public Inferior(String codigo, String nombre, double precioBase,
                    Proveedor proveedor, int tallaCintura, String corte) {

        super(codigo, nombre, precioBase, proveedor);

        setTallaCintura(tallaCintura);
        setCorte(corte);
    }
    public int getTallaCintura(){
        return tallaCintura;
    }
    public void setTallaCintura(int tallaCintura){
        if(tallaCintura < 36 || tallaCintura > 52){
            throw new IllegalArgumentException(
                    "La talla de cintura debe estar entre 36 y 52"
            );
        }
        this.tallaCintura = tallaCintura;
    }
    public String getCorte(){
        return corte;
    }
    public void setCorte( String corte){
        if (corte == null || !corte.trim().toLowerCase().matches("recto|slim|holgado")){
            throw new IllegalArgumentException(
                    "El corte debe ser recto, slim u holgado"
            );
        }
        this.corte = corte.trim().toLowerCase();
    }
    @Override
    public double calcularPrecioFinal() {
        double precioFinal = getPrecioBase();
        if(corte.equals("slim") || corte.equals("holgado")){
            precioFinal += 4000;
        }
        return precioFinal;
    }
    @Override
    public double calcularPrecioOferta(){
        double precioFinal = calcularPrecioFinal();
        double precioOferta = precioFinal * 0.85;
        return Math.round(precioOferta);
    }
}
