package model;

public abstract class Prenda {
    private String codigo;
    private String nombre;
    private double precioBase;
    private int stock;

    public Prenda(String codigo, String nombre, double precioBase, int stock) {
        setcodigo = codigo;
        setnombre = nombre;
        setPrecioBase(precioBase);
        setstock = stock;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        if (codigo == null || codigo.trim().isEmpty()){
            throw new IllegalArgumentEception("El codigo no puede estar vacio");
        }
        this.codigo = codigo
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        if (nombre == null || nombre.trim().isEmpty()){
            throw new IllegalArgumentException("El nombre no puede estar vacio");
        }
        this.nombre = nombre;
    }

    public double getPrecioBase() {
        return precioBase;
    }

    public void setPrecioBase(double precioBase) {
        if (precioBase <= 0 || precioBase > 180000){
            throw new IllegalArgumentException("El precio debe ser mayor a 0 y menor a 180.000")
        }
        this.precioBase = precioBase;
    }

    public int getStock() {
        return stock;
    }

    public void setStock(int stock) {
        if (stock < 0 || stock > 500) {
            throw new IllegalArgumentException("El stock debe estar entre 0 y 500 unidades")
        }
        this.stock = stock;
    }
}