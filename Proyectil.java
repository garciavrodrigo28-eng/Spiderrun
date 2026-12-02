
package spiderrun.entidades;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Rectangle;
import spiderrun.mundo.Mapa;

public class Proyectil {

    private double x;
    private double y;

    private double velocidadX;
    private double velocidadY;

    private int velocidad = 10;
    private int tamano = 8;

    private boolean activo = true;

    public Proyectil(int x, int y, int destinoX, int destinoY) {

        this.x = x;
        this.y = y;

        double diferenciaX = destinoX - x;
        double diferenciaY = destinoY - y;

        double distancia = Math.sqrt(
                diferenciaX * diferenciaX +
                        diferenciaY * diferenciaY
        );

        if (distancia != 0) {
            velocidadX = (diferenciaX / distancia) * velocidad;
            velocidadY = (diferenciaY / distancia) * velocidad;
        }
    }

    public void actualizar(Mapa mapa) {

        if (!activo) return;

        double nuevoX = x + velocidadX;
        double nuevoY = y + velocidadY;

        if (mapa.hayColision(
                (int) nuevoX,
                (int) nuevoY,
                tamano,
                tamano)) {

            activo = false;
            return;
        }

        x = nuevoX;
        y = nuevoY;
    }

    public void dibujar(Graphics g) {

        if (!activo) return;

        g.setColor(Color.CYAN);
        g.fillOval((int) x, (int) y, tamano, tamano);
    }

    public boolean estaActivo() {
        return activo;
    }

    public boolean colisionaCon(Arania arania) {

        Rectangle limitesProyectil = new Rectangle(
                (int) x, (int) y, tamano, tamano
        );

        return activo &&
                limitesProyectil.intersects(arania.getLimites());
    }

    public boolean colisionaCon(AraniaEmboscadora arania) {

        Rectangle limitesProyectil = new Rectangle(
                (int) x, (int) y, tamano, tamano
        );

        return activo &&
                limitesProyectil.intersects(arania.getLimites());
    }

    public boolean colisionaCon(AraniaMutante arania) {

        Rectangle limitesProyectil = new Rectangle(
                (int) x, (int) y, tamano, tamano
        );

        return activo &&
                limitesProyectil.intersects(arania.getLimites());
    }

    public boolean colisionaCon(AraniaAtrapadora arania) {

        Rectangle limitesProyectil = new Rectangle(
                (int) x, (int) y, tamano, tamano
        );

        return activo &&
                limitesProyectil.intersects(arania.getLimites());
    }

    public void desactivar() {
        activo = false;
    }
}
