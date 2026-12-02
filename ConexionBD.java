package spiderrun.datos;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexionBD {

    private static final String URL = "jdbc:sqlite:spiderrun.db";

    public static Connection conectar() {
        try {
            Connection conexion = DriverManager.getConnection(URL);
            System.out.println("Conexion a la base de datos exitosa");
            return conexion;

        } catch (SQLException e) {
            System.out.println("Error al conectar con la base de datos: " + e.getMessage());
            return null;
        }
    }
}
