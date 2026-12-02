package spiderrun.datos;

public class Puntuacion {

    private String nombre;
    private int puntos;

    public Puntuacion(String nombre, int puntos) {
        this.nombre = nombre;
        this.puntos = puntos;
    }

    public String getNombre() {
        return nombre;
    }

    public int getPuntos() {
        return puntos;
    }
}