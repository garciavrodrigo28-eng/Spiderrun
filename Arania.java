
package spiderrun.entidades;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import spiderrun.mundo.Mapa;

public class Arania {

    private int x;
    private int y;
    private int ancho = 30;
    private int alto = 30;

    private int vida = 50;
    private int velocidad = 2;

    private boolean atacando = false;
    private boolean danioAplicado = false;

    // Sistema de parálisis eléctrica.
    private boolean paralizada = false;
    private long inicioParalisis = 0;
    private final int duracionParalisis = 1000;

    private long inicioAtaque = 0;
    private long ultimoAtaque = 0;

    private final int tiempoPreparacion = 300;
    private final int duracionAtaque = 650;
    private final int esperaAtaque = 1300;

    public Arania(int x, int y) {
        this.x = x;
        this.y = y;
    }

    public void perseguir(Jugador jugador, Mapa mapa) {

        if (paralizada) {

            if (System.currentTimeMillis() - inicioParalisis
                    < duracionParalisis) {
                return;
            }

            paralizada = false;
            atacando = false;
        }

        int centroX = x + ancho / 2;
        int centroY = y + alto / 2;

        int diferenciaX = jugador.getCentroX() - centroX;
        int diferenciaY = jugador.getCentroY() - centroY;

        double distancia = Math.sqrt(
                diferenciaX * diferenciaX +
                        diferenciaY * diferenciaY
        );

        if (distancia == 0) return;

        int dx = (int) Math.round((diferenciaX / distancia) * velocidad);
        int dy = (int) Math.round((diferenciaY / distancia) * velocidad);

        int nuevoX = x + dx;
        int nuevoY = y + dy;

        if (!mapa.hayColision(nuevoX, y, ancho, alto)) {
            x = nuevoX;
        }

        if (!mapa.hayColision(x, nuevoY, ancho, alto)) {
            y = nuevoY;
        }
    }

    // Activa la parálisis eléctrica.
    public void paralizar() {
        paralizada = true;
        inicioParalisis = System.currentTimeMillis();
        atacando = false;
    }

    public boolean estaParalizada() {
        if (paralizada &&
                System.currentTimeMillis() - inicioParalisis
                        >= duracionParalisis) {
            paralizada = false;
        }

        return paralizada;
    }

    public boolean actualizarAtaque(Jugador jugador) {

        if (estaParalizada()) {
            return false;
        }

        long ahora = System.currentTimeMillis();

        Rectangle limitesJugador = new Rectangle(
                jugador.getCentroX() - 15,
                jugador.getCentroY() - 15,
                30, 30
        );

        boolean contacto = getLimites().intersects(limitesJugador);
        boolean golpe = false;

        if (!atacando && contacto &&
                ahora - ultimoAtaque >= esperaAtaque) {

            atacando = true;
            danioAplicado = false;
            inicioAtaque = ahora;
            ultimoAtaque = ahora;
        }

        if (atacando) {

            long tiempo = ahora - inicioAtaque;

            if (tiempo >= tiempoPreparacion && !danioAplicado) {

                if (contacto) {
                    golpe = true;
                }

                danioAplicado = true;
            }

            if (tiempo >= duracionAtaque) {
                atacando = false;
            }
        }

        return golpe;
    }

    public void recibirDanio(int cantidad) {
        vida -= cantidad;

        if (vida < 0) {
            vida = 0;
        }
    }

    public int getVida() {
        return vida;
    }

    public boolean estaViva() {
        return vida > 0;
    }

    public Rectangle getLimites() {
        return new Rectangle(x, y, ancho, alto);
    }

    public void dibujar(Graphics g) {

        Graphics2D g2 = (Graphics2D) g.create();

        g2.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON
        );

        int centroX = x + ancho / 2;
        int centroY = y + alto / 2;

        boolean electrica = estaParalizada();

        // Movimiento de las patas.
        double movimiento = Math.sin(
                System.currentTimeMillis() / 90.0
        ) * 2;

        // Resplandor según el estado.
        if (electrica) {
            g2.setColor(new Color(0, 220, 255, 65));
            g2.fillOval(x - 5, y - 5, ancho + 10, alto + 10);

        } else if (atacando) {
            g2.setColor(new Color(255, 100, 0, 65));
            g2.fillOval(x - 5, y - 5, ancho + 10, alto + 10);
        }

        // Patas traseras y delanteras.
        Color patas = electrica
                ? new Color(100, 210, 220)
                : new Color(25, 20, 25);

        g2.setColor(patas);
        g2.setStroke(new java.awt.BasicStroke(2.2f));

        for (int i = 0; i < 4; i++) {

            int desplazamientoY = i * 5 + 6;

            int movimientoPata = (int) movimiento;

            // Pata izquierda.
            int inicioIzqX = x + 9;
            int inicioIzqY = y + desplazamientoY;

            int rodillaIzqX = x + 4 - movimientoPata;
            int rodillaIzqY = inicioIzqY - 3;

            int pieIzqX = x + 1 - movimientoPata;
            int pieIzqY = inicioIzqY + (i % 2 == 0 ? -4 : 4);

            g2.drawLine(
                    inicioIzqX, inicioIzqY,
                    rodillaIzqX, rodillaIzqY
            );
            g2.drawLine(
                    rodillaIzqX, rodillaIzqY,
                    pieIzqX, pieIzqY
            );

            // Pata derecha.
            int inicioDerX = x + 21;
            int rodillaDerX = x + 26 + movimientoPata;
            int pieDerX = x + 29 + movimientoPata;

            g2.drawLine(
                    inicioDerX, inicioIzqY,
                    rodillaDerX, rodillaIzqY
            );
            g2.drawLine(
                    rodillaDerX, rodillaIzqY,
                    pieDerX, pieIzqY
            );

            // Articulaciones.
            g2.fillOval(rodillaIzqX - 2, rodillaIzqY - 2, 4, 4);
            g2.fillOval(rodillaDerX - 2, rodillaIzqY - 2, 4, 4);
        }

        g2.setStroke(new java.awt.BasicStroke(1));

        // Sombra del cuerpo.
        g2.setColor(new Color(0, 0, 0, 130));
        g2.fillOval(x + 7, y + 8, 17, 17);

        // Abdomen.
        g2.setColor(electrica
                ? new Color(30, 100, 115)
                : new Color(30, 25, 32));

        g2.fillOval(x + 7, y + 12, 17, 15);

        // Brillo del abdomen.
        g2.setColor(electrica
                ? Color.CYAN
                : new Color(90, 40, 50));

        g2.drawArc(x + 9, y + 14, 12, 9, 20, 130);

        // Cabeza.
        g2.setColor(electrica
                ? new Color(50, 130, 145)
                : new Color(45, 35, 43));

        g2.fillOval(x + 10, y + 3, 12, 12);

        // Contorno de la cabeza.
        g2.setColor(new Color(100, 70, 80));
        g2.drawOval(x + 10, y + 3, 12, 12);

        // Ojos brillantes.
        if (electrica) {
            g2.setColor(Color.WHITE);
        } else {
            g2.setColor(atacando
                    ? Color.ORANGE
                    : new Color(255, 20, 35));
        }

        g2.fillOval(x + 12, y + 6, 3, 3);
        g2.fillOval(x + 18, y + 6, 3, 3);

        // Brillo de los ojos.
        g2.setColor(Color.WHITE);
        g2.fillOval(x + 13, y + 6, 1, 1);
        g2.fillOval(x + 19, y + 6, 1, 1);

        // Indicador de estado.
        if (electrica) {
            g2.setColor(Color.WHITE);
            g2.drawString("Z", x + 12, y - 8);

        } else if (atacando) {
            g2.setColor(Color.ORANGE);
            g2.drawString("!", x + 12, y - 8);
        }

        // Vida de la araña.
        g2.setColor(Color.WHITE);
        g2.drawString("" + vida, x + 8, y - 5);

        g2.dispose();
    }
}
