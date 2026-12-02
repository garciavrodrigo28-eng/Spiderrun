

package spiderrun.entidades;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.BasicStroke;
import java.awt.Rectangle;
import spiderrun.mundo.Mapa;

public class ProyectilVeneno {

    private double x;
    private double y;

    private double velocidadX;
    private double velocidadY;

    private boolean activo = true;

    public ProyectilVeneno(int x, int y, int destinoX, int destinoY) {

        this.x = x;
        this.y = y;

        double diferenciaX = destinoX - x;
        double diferenciaY = destinoY - y;

        double distancia = Math.hypot(diferenciaX, diferenciaY);

        if (distancia > 0) {

            velocidadX = (diferenciaX / distancia) * 5;
            velocidadY = (diferenciaY / distancia) * 5;
        }
    }

    public void actualizar(Mapa mapa) {

        if (!activo) {
            return;
        }

        double nuevoX = x + velocidadX;
        double nuevoY = y + velocidadY;

        if (mapa.hayColision((int) nuevoX, (int) nuevoY, 14, 14)) {

            activo = false;
            return;
        }

        x = nuevoX;
        y = nuevoY;
    }

    public boolean colisionaCon(Jugador jugador) {

        Rectangle veneno = new Rectangle(
                (int) x, (int) y, 14, 14
        );

        Rectangle jugadorRect = new Rectangle(
                jugador.getCentroX() - 17,
                jugador.getCentroY() - 17,
                34, 34
        );

        return veneno.intersects(jugadorRect);
    }

    public boolean estaActivo() {
        return activo;
    }

    public void desactivar() {
        activo = false;
    }

    // NUEVO DISEÑO DEL PROYECTIL TÓXICO
    public void dibujar(Graphics g) {

        if (!activo) {
            return;
        }

        Graphics2D g2 = (Graphics2D) g.create();

        int posX = (int) x;
        int posY = (int) y;

        // Dirección contraria al movimiento para dibujar el rastro
        int rastroX = (int) (x - velocidadX * 3);
        int rastroY = (int) (y - velocidadY * 3);

        // RASTRO TÓXICO
        g2.setStroke(new BasicStroke(
                9,
                BasicStroke.CAP_ROUND,
                BasicStroke.JOIN_ROUND
        ));

        g2.setColor(new Color(30, 180, 20, 45));
        g2.drawLine(posX + 7, posY + 7, rastroX + 7, rastroY + 7);

        g2.setStroke(new BasicStroke(
                4,
                BasicStroke.CAP_ROUND,
                BasicStroke.JOIN_ROUND
        ));

        g2.setColor(new Color(80, 255, 20, 100));
        g2.drawLine(posX + 7, posY + 7, rastroX + 7, rastroY + 7);

        // AURA EXTERIOR
        g2.setColor(new Color(30, 255, 0, 35));
        g2.fillOval(posX - 8, posY - 8, 30, 30);

        g2.setColor(new Color(50, 255, 0, 65));
        g2.fillOval(posX - 4, posY - 4, 22, 22);

        // CUERPO DEL PROYECTIL
        g2.setColor(new Color(20, 100, 15));
        g2.fillOval(posX, posY, 14, 14);

        g2.setColor(new Color(65, 230, 20));
        g2.fillOval(posX + 2, posY + 2, 10, 10);

        // CENTRO BRILLANTE
        g2.setColor(new Color(190, 255, 30));
        g2.fillOval(posX + 4, posY + 3, 6, 6);

        g2.setColor(Color.WHITE);
        g2.fillOval(posX + 5, posY + 4, 3, 3);

        // PEQUEÑAS PARTÍCULAS
        g2.setColor(new Color(120, 255, 30, 180));

        g2.fillOval(posX - 5, posY + 2, 4, 4);
        g2.fillOval(posX + 13, posY - 4, 3, 3);
        g2.fillOval(posX + 10, posY + 15, 4, 4);

        g2.dispose();
    }
}
