package spiderrun.datos;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

public class GestorPuntuaciones {

    public GestorPuntuaciones() {
        crearTabla(); // Crea la tabla al iniciar el gestor
    }

    private void crearTabla() {
        String sql = "CREATE TABLE IF NOT EXISTS puntuaciones (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "nombre TEXT NOT NULL, " +
                "puntos INTEGER NOT NULL)";

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement consulta = conexion.prepareStatement(sql)) {

            consulta.executeUpdate();

        } catch (SQLException e) {
            System.out.println("Error al crear la tabla: " + e.getMessage());
        }
    }

    public void guardarPuntuacion(String nombre, int puntos) {
        String sql = "INSERT INTO puntuaciones(nombre, puntos) VALUES(?, ?)";

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement consulta = conexion.prepareStatement(sql)) {

            consulta.setString(1, nombre);
            consulta.setInt(2, puntos);
            consulta.executeUpdate();

            System.out.println("Puntuacion guardada correctamente");

        } catch (SQLException e) {
            System.out.println("Error al guardar puntuacion: " + e.getMessage());
        }
    }

    public ArrayList<Puntuacion> obtenerMejoresPuntuaciones() {
        ArrayList<Puntuacion> puntuaciones = new ArrayList<>();

        String sql = "SELECT nombre, puntos FROM puntuaciones " +
                "ORDER BY puntos DESC LIMIT 10";

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement consulta = conexion.prepareStatement(sql);
             ResultSet resultado = consulta.executeQuery()) {

            while (resultado.next()) {
                String nombre = resultado.getString("nombre");
                int puntos = resultado.getInt("puntos");

                puntuaciones.add(new Puntuacion(nombre, puntos));
            }

        } catch (SQLException e) {
            System.out.println("Error al obtener puntuaciones: " + e.getMessage());
        }

        return puntuaciones;
    }
}
