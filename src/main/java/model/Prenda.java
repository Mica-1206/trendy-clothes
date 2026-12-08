package model;

public abstract class Prenda {
    private String codigo;
    private String nombre;
    private double precioBase;
    private String estado;
    private Proveedor proveedor;

    public Prenda(String codigo, String nombre, double precioBase, Proveedor proveedor) {
        setCodigo(codigo);
        setNombre(nombre);
        setPrecioBase(precioBase);
        setEstado("Ingresada");
        setProveedor(proveedor);
    }


    public String getCodigo() {
        return codigo;
    }

    private void setCodigo(String codigo) {
        if (codigo == null || !codigo.trim().matches("[A-Z]{3}-[0-9]{3}")){
            throw new IllegalArgumentException("El codigo debe contener 3 letras-3 números");
        }
        this.codigo = codigo.trim();
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        if (nombre == null || nombre.trim().isEmpty()){
            throw new IllegalArgumentException("El nombre no puede estar vacío");
        }
        this.nombre = nombre.trim();
    }

    public double getPrecioBase() {
        return precioBase;
    }

    public void setPrecioBase(double precioBase) {
        if (precioBase <= 0 || precioBase > 180000 || precioBase != Math.floor(precioBase)){
            throw new IllegalArgumentException("El precio debe ser mayor a 0 y hasta $180.000");
        }
        this.precioBase = precioBase;
    }

    public String getEstado() {
        return estado;
    }
    public void setEstado(String estado) {
        if (estado == null || !(estado.equals("Ingresada") || estado.equals("En exhibición") || estado.equals("Reservada") || estado.equals("Vendida"))){
            throw new IllegalArgumentException("El estado debe ser Ingresada, En exhibicion, reservada o Vendida");
        }
        this.estado = estado;
    }
    public Proveedor getProveedor() {
        return proveedor;
    }
    public void setProveedor(Proveedor proveedor){
        if (proveedor == null) {
            throw new IllegalArgumentException("La prenda debe tener un proveedor");
        }
        this.proveedor = proveedor;
    }

    public abstract double calcularPrecioFinal();
}