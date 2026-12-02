

package spiderrun.entidades;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Rectangle;

public class Telarana {

    private int x;
    private int y;
    private int ancho = 55;
    private int alto = 55;

    private boolean activa = true;

    private long tiempoCreacion;
    private final long duracion = 8000;

    public Telarana(int x, int y) {
        this.x = x;
        this.y = y;

        tiempoCreacion = System.currentTimeMillis();
    }

    public void actualizar() {

        if (System.currentTimeMillis() - tiempoCreacion >= duracion) {
            activa = false;
        }
    }

    public boolean afectaJugador(Jugador jugador) {

        Rectangle zona = new Rectangle(x, y, ancho, alto);

        Rectangle jugadorZona = new Rectangle(
                jugador.getCentroX() - 15,
                jugador.getCentroY() - 15,
                30, 30
        );

        return activa && zona.intersects(jugadorZona);
    }

    public void desactivar() {
        activa = false;
    }

    public boolean estaActiva() {
        return activa;
    }

    public void dibujar(Graphics g) {

        if (!activa) return;

        g.setColor(new Color(180, 180, 200));

        int centroX = x + ancho / 2;
        int centroY = y + alto / 2;

        g.drawLine(x, y, x + ancho, y + alto);
        g.drawLine(x + ancho, y, x, y + alto);
        g.drawLine(centroX, y, centroX, y + alto);
        g.drawLine(x, centroY, x + ancho, centroY);

        g.drawOval(x + 8, y + 8, ancho - 16, alto - 16);
        g.drawOval(x + 18, y + 18, ancho - 36, alto - 36);
    }
}
