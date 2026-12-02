
package spiderrun.entidades;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;

public class AraniaAtrapadora {

    private int x;
    private int y;

    private int vida = 20;
    private final int vidaMaxima = 20;

    private int ancho = 32;
    private int alto = 28;

    private boolean viva = true;

    private long ultimoDisparo = 0;
    private final long intervaloDisparo = 2500;

    public AraniaAtrapadora(int x, int y) {
        this.x = x;
        this.y = y;
    }

    public void recibirDanio(int cantidad) {
        if (!viva) return;

        vida -= cantidad;

        if (vida <= 0) {
            vida = 0;
            viva = false;
        }
    }

    public boolean estaViva() {
        return viva;
    }

    public Rectangle getLimites() {
        return new Rectangle(x, y, ancho, alto);
    }

    public int getCentroX() {
        return x + ancho / 2;
    }

    public int getCentroY() {
        return y + alto / 2;
    }

    public boolean puedeDisparar() {

        return viva &&
                System.currentTimeMillis() - ultimoDisparo >= intervaloDisparo;
    }

    public ProyectilTelarana disparar(Jugador jugador) {

        if (!puedeDisparar()) return null;

        ultimoDisparo = System.currentTimeMillis();

        return new ProyectilTelarana(
                getCentroX(),
                getCentroY(),
                jugador.getCentroX(),
                jugador.getCentroY()
        );
    }

    public void dibujar(Graphics g) {

        if (!viva) return;

        Graphics2D g2 = (Graphics2D) g.create();

        g2.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON
        );

        // Patas.
        g2.setColor(new Color(90, 15, 35));
        g2.drawLine(x + 8, y + 10, x, y + 3);
        g2.drawLine(x + 8, y + 18, x, y + 25);
        g2.drawLine(x + 24, y + 10, x + 32, y + 3);
        g2.drawLine(x + 24, y + 18, x + 32, y + 25);

        // Cuerpo.
        g2.setColor(new Color(105, 20, 45));
        g2.fillOval(x + 5, y + 5, 22, 20);

        // Cabeza.
        g2.setColor(new Color(45, 10, 25));
        g2.fillOval(x + 10, y, 12, 12);

        // Ojos.
        g2.setColor(Color.RED);
        g2.fillOval(x + 12, y + 4, 3, 3);
        g2.fillOval(x + 18, y + 4, 3, 3);

        // Brillo del cuerpo.
        g2.setColor(new Color(190, 35, 65));
        g2.drawArc(x + 9, y + 9, 14, 10, 20, 130);

        // Barra de vida.
        g2.setColor(Color.BLACK);
        g2.fillRect(x, y - 7, ancho, 4);

        g2.setColor(Color.RED);
        g2.fillRect(
                x,
                y - 7,
                (int) (ancho * (vida / (double) vidaMaxima)),
                4
        );

        g2.dispose();
    }
}
