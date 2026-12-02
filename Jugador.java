
package spiderrun.entidades;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.util.List;
import spiderrun.mundo.Mapa;

public class Jugador {

    private int x;
    private int y;
    private int ancho = 30;
    private int alto = 30;

    private int velocidad = 5;

    private int mouseX;
    private int mouseY;

    private int vida = 100;
    private final int vidaMaxima = 100;

    private boolean ralentizado = false;
    private boolean atrapado = false;

    private int intentosEscape = 0;

    // Tiempo de inmovilización temporal.
    private long tiempoInmovilizado = 0;

    public Jugador(int x, int y) {
        this.x = x;
        this.y = y;

        mouseX = x + ancho / 2;
        mouseY = y;
    }

    public void mover(int dx, int dy, Mapa mapa) {
        mover(dx, dy, mapa, null);
    }

    public void mover(int dx, int dy, Mapa mapa, List<Caja> cajas) {

        if (atrapado || estaInmovilizado()) return;

        int velocidadActual = ralentizado ? 2 : velocidad;

        int nuevoX = x + dx * velocidadActual;
        int nuevoY = y + dy * velocidadActual;

        if (puedeMover(nuevoX, y, mapa, cajas)) {
            x = nuevoX;
        }

        if (puedeMover(x, nuevoY, mapa, cajas)) {
            y = nuevoY;
        }
    }

    private boolean puedeMover(int nuevoX, int nuevoY,
                               Mapa mapa, List<Caja> cajas) {

        if (mapa.hayColision(nuevoX, nuevoY, ancho, alto)) {
            return false;
        }

        if (cajas != null) {

            Rectangle jugador = new Rectangle(
                    nuevoX, nuevoY, ancho, alto
            );

            for (Caja caja : cajas) {

                if (!caja.estaAbierta() &&
                        jugador.intersects(caja.getLimites())) {
                    return false;
                }
            }
        }

        return true;
    }

    public void apuntar(int mouseX, int mouseY) {
        this.mouseX = mouseX;
        this.mouseY = mouseY;
    }

    public void recibirDanio(int cantidad) {
        vida -= cantidad;
        if (vida < 0) vida = 0;
    }

    public void curar(int cantidad) {
        vida += cantidad;
        if (vida > vidaMaxima) vida = vidaMaxima;
    }

    public void aplicarTelarana() {
        ralentizado = true;
    }

    public void quitarTelarana() {
        ralentizado = false;
    }

    public void atrapar() {
        atrapado = true;
        ralentizado = false;
        intentosEscape = 0;
    }

    public void intentarEscapar() {

        if (!atrapado) return;

        intentosEscape++;

        if (intentosEscape >= 10) {
            atrapado = false;
            intentosEscape = 0;
        }
    }

    // Inmoviliza al jugador durante 2 segundos.
    public void inmovilizarTemporalmente() {
        tiempoInmovilizado = System.currentTimeMillis() + 1000;
    }

    public boolean estaInmovilizado() {
        return System.currentTimeMillis() < tiempoInmovilizado;
    }

    public boolean estaAtrapado() {
        return atrapado;
    }

    public boolean estaRalentizado() {
        return ralentizado;
    }

    public int getIntentosEscape() {
        return intentosEscape;
    }

    public int getVida() {
        return vida;
    }

    public int getVidaMaxima() {
        return vidaMaxima;
    }

    public int getCentroX() {
        return x + ancho / 2;
    }

    public int getCentroY() {
        return y + alto / 2;
    }

    public void dibujar(Graphics g) {

        Graphics2D g2 = (Graphics2D) g.create();

        g2.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON
        );

        int centroX = getCentroX();
        int centroY = getCentroY();

        // Sombra del personaje.
        g2.setColor(new Color(0, 0, 0, 130));
        g2.fillOval(x + 2, y + 4, ancho, alto);

        // Piernas y botas.
        g2.setColor(new Color(25, 25, 30));
        g2.fillRoundRect(x + 7, y + 17, 7, 12, 4, 4);
        g2.fillRoundRect(x + 17, y + 17, 7, 12, 4, 4);

        g2.setColor(new Color(90, 90, 100));
        g2.fillRoundRect(x + 7, y + 24, 7, 5, 3, 3);
        g2.fillRoundRect(x + 17, y + 24, 7, 5, 3, 3);

        // Brazos.
        g2.setColor(new Color(35, 45, 65));
        g2.fillRoundRect(x + 2, y + 10, 8, 13, 5, 5);
        g2.fillRoundRect(x + 20, y + 10, 8, 13, 5, 5);

        // Manos.
        g2.setColor(new Color(180, 140, 110));
        g2.fillOval(x + 3, y + 18, 6, 6);
        g2.fillOval(x + 21, y + 18, 6, 6);

        // Chaqueta.
        g2.setColor(new Color(20, 45, 85));
        g2.fillRoundRect(x + 7, y + 8, 16, 16, 7, 7);

        // Detalles de la chaqueta.
        g2.setColor(new Color(65, 115, 180));
        g2.drawLine(centroX, y + 10, centroX, y + 22);
        g2.drawLine(x + 9, y + 15, x + 12, y + 18);
        g2.drawLine(x + 21, y + 15, x + 18, y + 18);

        // Cabeza.
        g2.setColor(new Color(190, 150, 120));
        g2.fillOval(x + 9, y, 12, 12);

        // Cabello.
        g2.setColor(new Color(35, 25, 22));
        g2.fillArc(x + 8, y - 1, 14, 10, 0, 180);

        // Contorno de la cabeza.
        g2.setColor(new Color(70, 45, 35));
        g2.drawOval(x + 9, y, 12, 12);

        // Pistola orientada hacia el mouse.
        double angulo = Math.atan2(
                mouseY - centroY,
                mouseX - centroX
        );

        Graphics2D arma = (Graphics2D) g2.create();
        arma.rotate(angulo, centroX, centroY);

        arma.setColor(new Color(35, 35, 40));
        arma.fillRoundRect(centroX + 4, centroY - 3, 14, 6, 2, 2);

        arma.setColor(new Color(150, 150, 160));
        arma.fillRect(centroX + 12, centroY - 2, 8, 3);

        arma.setColor(Color.BLACK);
        arma.drawRoundRect(centroX + 4, centroY - 3, 14, 6, 2, 2);

        arma.dispose();

        // Indicadores de estado.
        if (estaInmovilizado()) {
            g2.setColor(Color.WHITE);
            g2.drawString("¡INMOVILIZADO!", x - 25, y - 10);

        } else if (atrapado) {
            g2.setColor(Color.WHITE);
            g2.drawString("¡ATRAPADO!", x - 15, y - 10);

        } else if (ralentizado) {
            g2.setColor(Color.CYAN);
            g2.drawString("RALENTIZADO", x - 20, y - 10);
        }

        g2.dispose();
    }
}
