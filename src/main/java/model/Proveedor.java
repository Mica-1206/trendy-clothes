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
        String numeroRut = rut.substring(0, rut.length() - 2);
        char digitoVerificador = rut.charAt(rut.length() - 1);

        int suma = 0;
        int multiplicador = 2;
        for (int i = numeroRut.length() - 1; i >= 0; i--){
            suma += Character.getNumericValue(numeroRut.charAt(i)) * multiplicador;
            multiplicador ++;
            if (multiplicador > 7){
                multiplicador = 2;
            }
        }
        int resto = suma % 11;
        int resultado = 11 - resto;

        String digitoEsperado;
        if (resultado == 11) {
            digitoEsperado = "0";
        } else if (resultado == 10){
            digitoEsperado = "K";
        } else {
            digitoEsperado = String.valueOf(resultado);
        }
        if (!digitoVerificadorEquals(digitoVerificador, digitoEsperado)){
            throw new IllegalArgumentException("El RUT no es valido.");
        }
        this.rut = rut;
    }

    private boolean digitoVerificadorEquals(char digito, String esperado) {
        return String.valueOf(digito).equals(esperado);
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        if (nombre == null || nombre.trim().length() < 3) {
            throw new IllegalArgumentException("El nombre debe tener al menos 3 caracteres.");
        }
        this.nombre = nombre.trim();
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        if (telefono == null || !telefono.trim().matches("[0-9]{9}")) {
            throw new IllegalArgumentException("El telefono debe tener 9 números.");
        }
        this.telefono = telefono.trim();
    }
    @Override
    public String toString() {
        return nombre;
    }
}
