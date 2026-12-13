package config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexionBD {

    private static final String USUARIO = "ADMIN";
    private static final String CLAVE = "DSanJoa2026.";
    private static final String SERVICIO = "poooracle_low";
    private static final String WALLET = "C:\\Users\\Usuario\\Downloads\\Wallet_poooracle";


    public static Connection conectar() throws SQLException {

        System.setProperty("oracle.net.tns_admin", WALLET);

        String url = "jdbc:oracle:thin:@" + SERVICIO;

        return DriverManager.getConnection(url, USUARIO, CLAVE);
    }
}