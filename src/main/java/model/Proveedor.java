package model;

public class Proveedor {
    private String rut;
    private String nombre;
    private String telefono;

    public Proveedor(String rut, String nombre, String telefono) {
        setRut(rut);
        setNombre(nombre);
        setTelefono(telefono);
    }

    public String getRut() {
        return rut;
    }

    public void setRut(String rut) {
        if (rut == null || rut.trim().isEmpty()) {
            throw new IllegalArgumentException("El RUT no puede estar vacio."
            );
        }

        rut = rut.trim().toUpperCase();

        if (rut.length() < 9 || rut.length() > 10) {
            throw new IllegalArgumentException("El RUT debe tener entre 9 y 10 caracteres, incluyendo el guion."
            );
        }

        if (!rut.matches("[0-9]{7,8}-[0-9K]")){
            throw new IllegalArgumentException(
                    "El rut debe escribirse sin puntos y con guion"
            );
        }
        this.rut = rut;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("El NOMBRE no puede estar vacio.");
        }
        this.nombre = nombre.trim();
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        if (telefono == null || !telefono.trim().matches("[0-9]{9}")) {
            throw new IllegalArgumentException("El TELEFONO debe tener 9 números.");
        }
        this.telefono = telefono.trim();
    }
}
