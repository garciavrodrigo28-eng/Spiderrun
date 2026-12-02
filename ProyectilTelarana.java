
package spiderrun.entidades;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Rectangle;
import spiderrun.mundo.Mapa;

public class ProyectilTelarana {

    private double x;
    private double y;

    private double velocidadX;
    private double velocidadY;

    private final int velocidad = 6;
    private final int tamano = 14;

    private boolean activo = true;

    public ProyectilTelarana(int x, int y, int destinoX, int destinoY) {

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

    public boolean colisionaCon(Jugador jugador) {

        Rectangle proyectil = new Rectangle(
                (int) x, (int) y, tamano, tamano
        );

        Rectangle zonaJugador = new Rectangle(
                jugador.getCentroX() - 15,
                jugador.getCentroY() - 15,
                30, 30
        );

        return activo && proyectil.intersects(zonaJugador);
    }

    public boolean estaActivo() {
        return activo;
    }

    public void desactivar() {
        activo = false;
    }

    public void dibujar(Graphics g) {

        if (!activo) return;

        g.setColor(new Color(210, 210, 225));
        g.fillOval((int) x, (int) y, tamano, tamano);

        g.setColor(new Color(100, 100, 120));
        g.drawOval((int) x, (int) y, tamano, tamano);

        g.drawLine(
                (int) x + 3, (int) y + 3,
                (int) x + 11, (int) y + 11
        );
    }
}
