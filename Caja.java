
package spiderrun.entidades;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GradientPaint;
import java.awt.RenderingHints;
import java.awt.Rectangle;

public class Caja {

    private int x;
    private int y;

    private int ancho = 28;
    private int alto = 28;

    private boolean especial;
    private boolean abierta = false;

    private boolean abriendo = false;
    private long inicioApertura = 0;

    private final long DURACION_APERTURA = 2000;

    public Caja(int x, int y, boolean especial) {
        this.x = x;
        this.y = y;
        this.especial = especial;
    }

    public void dibujar(Graphics g) {

        if (abierta) return;

        Graphics2D g2 = (Graphics2D) g.create();

        g2.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON
        );

        // Sombra debajo de la caja.
        g2.setColor(new Color(0, 0, 0, 120));
        g2.fillRoundRect(x + 3, y + 4, ancho, alto, 5, 5);

        if (especial) {
            dibujarCofre(g2);
        } else {
            dibujarCajaMadera(g2);
        }

        // Barra de apertura.
        if (abriendo) {

            int barraAncho = 38;
            int barraAlto = 5;

            int progreso = (int) (
                    ((System.currentTimeMillis() - inicioApertura)
                            / (double) DURACION_APERTURA) * barraAncho
            );

            progreso = Math.min(progreso, barraAncho);

            g2.setColor(Color.DARK_GRAY);
            g2.fillRoundRect(x - 5, y - 12, barraAncho, barraAlto, 4, 4);

            g2.setColor(Color.MAGENTA);
            g2.fillRoundRect(x - 5, y - 12, progreso, barraAlto, 4, 4);

            g2.setColor(Color.WHITE);
            g2.drawRoundRect(x - 5, y - 12, barraAncho, barraAlto, 4, 4);
        }

        g2.dispose();
    }

    private void dibujarCajaMadera(Graphics2D g) {

        // Base de madera oscura.
        g.setPaint(new GradientPaint(
                x, y, new Color(125, 76, 38),
                x + ancho, y + alto, new Color(55, 29, 17)
        ));
        g.fillRoundRect(x, y, ancho, alto, 4, 4);

        // Tablas de madera.
        g.setColor(new Color(155, 100, 55));
        g.fillRect(x + 3, y + 3, ancho - 6, 6);
        g.fillRect(x + 3, y + 12, ancho - 6, 5);
        g.fillRect(x + 3, y + 20, ancho - 6, 5);

        // Separaciones entre tablas.
        g.setColor(new Color(65, 35, 20));
        g.drawLine(x + 3, y + 10, x + ancho - 3, y + 10);
        g.drawLine(x + 3, y + 18, x + ancho - 3, y + 18);

        // Refuerzos metálicos.
        g.setColor(new Color(65, 65, 70));
        g.fillRect(x + 2, y + 2, 4, alto - 4);
        g.fillRect(x + ancho - 6, y + 2, 4, alto - 4);

        g.setColor(new Color(160, 160, 165));
        g.drawRect(x + 2, y + 2, 4, alto - 4);
        g.drawRect(x + ancho - 6, y + 2, 4, alto - 4);

        // Clavos metálicos.
        g.setColor(new Color(210, 190, 150));
        g.fillOval(x + 3, y + 3, 2, 2);
        g.fillOval(x + ancho - 5, y + 3, 2, 2);
        g.fillOval(x + 3, y + alto - 5, 2, 2);
        g.fillOval(x + ancho - 5, y + alto - 5, 2, 2);

        // Borde exterior.
        g.setColor(new Color(35, 20, 12));
        g.drawRoundRect(x, y, ancho, alto, 4, 4);
    }

    private void dibujarCofre(Graphics2D g) {

        // Resplandor violeta.
        g.setColor(new Color(150, 20, 255, 55));
        g.fillOval(x - 5, y - 5, ancho + 10, alto + 10);

        // Base oscura.
        g.setPaint(new GradientPaint(
                x, y, new Color(75, 30, 100),
                x + ancho, y + alto, new Color(20, 10, 35)
        ));
        g.fillRoundRect(x, y, ancho, alto, 6, 6);

        // Tapa del cofre.
        g.setColor(new Color(100, 45, 135));
        g.fillRoundRect(x + 3, y + 3, ancho - 6, 9, 4, 4);

        // División de la tapa.
        g.setColor(new Color(190, 100, 255));
        g.drawLine(x + 3, y + 12, x + ancho - 3, y + 12);

        // Refuerzos metálicos violetas.
        g.setColor(new Color(190, 100, 255));
        g.drawRoundRect(x + 1, y + 1, ancho - 3, alto - 3, 5, 5);

        // Cerradura dorada.
        g.setColor(new Color(255, 210, 90));
        g.fillRoundRect(x + 11, y + 12, 7, 9, 3, 3);

        g.setColor(new Color(80, 35, 100));
        g.fillOval(x + 13, y + 14, 3, 3);
        g.drawLine(x + 14, y + 16, x + 14, y + 19);

        // Brillo superior.
        g.setColor(new Color(240, 190, 255));
        g.drawLine(x + 7, y + 4, x + 13, y + 4);

        // Borde final.
        g.setColor(new Color(80, 25, 120));
        g.drawRoundRect(x, y, ancho, alto, 6, 6);
    }

    public Rectangle getLimites() {
        return new Rectangle(x, y, ancho, alto);
    }

    public boolean esEspecial() {
        return especial;
    }

    public boolean estaAbierta() {
        return abierta;
    }

    public boolean estaAbriendo() {
        return abriendo;
    }

    public void iniciarApertura() {

        if (!abierta && !abriendo) {
            abriendo = true;
            inicioApertura = System.currentTimeMillis();
        }
    }

    public void cancelarApertura() {
        abriendo = false;
        inicioApertura = 0;
    }

    public boolean actualizarApertura() {

        if (!abriendo || abierta) {
            return false;
        }

        if (System.currentTimeMillis() - inicioApertura >= DURACION_APERTURA) {
            abierta = true;
            abriendo = false;
            return true;
        }

        return false;
    }

    public void abrir() {
        abierta = true;
        abriendo = false;
    }
}
