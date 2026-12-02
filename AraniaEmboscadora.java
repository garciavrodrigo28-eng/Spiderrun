
package spiderrun.entidades;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import spiderrun.mundo.Mapa;

public class AraniaEmboscadora {

    private int x;
    private int y;

    private int ancho = 35;
    private int alto = 35;

    private int vida = 80;
    private int velocidad = 3;

    private boolean escondida = true;
    private boolean emergiendo = false;
    private boolean visible = false;

    private long inicioEmergencia = 0;

    private final int rangoDeteccion = 150;
    private final int tiempoEmergencia = 1200;

    // Variables para el salto.
    private boolean preparandoSalto = false;
    private boolean saltando = false;

    private long inicioPreparacion = 0;
    private long inicioSalto = 0;
    private long ultimoSalto = 0;

    private int destinoX;
    private int destinoY;

    private final int tiempoPreparacion = 500;
    private final int tiempoSalto = 350;
    private final int tiempoEsperaSalto = 1800;

    private int inicioX;
    private int inicioY;

    // Sistema de parálisis eléctrica.
    private boolean paralizada = false;
    private long inicioParalisis = 0;
    private final int duracionParalisis = 1000;

    public AraniaEmboscadora(int x, int y) {
        this.x = x;
        this.y = y;
    }

    public void actualizar(Jugador jugador, Mapa mapa) {

        // Comprobar parálisis.
        if (estaParalizada()) {
            return;
        }

        int diferenciaX = jugador.getCentroX() - (x + ancho / 2);
        int diferenciaY = jugador.getCentroY() - (y + alto / 2);

        double distancia = Math.sqrt(
                diferenciaX * diferenciaX +
                        diferenciaY * diferenciaY
        );

        // Detectar al jugador.
        if (escondida && distancia <= rangoDeteccion) {
            escondida = false;
            emergiendo = true;
            inicioEmergencia = System.currentTimeMillis();
        }

        // Animación de salida del suelo.
        if (emergiendo) {

            if (System.currentTimeMillis() - inicioEmergencia
                    >= tiempoEmergencia) {

                emergiendo = false;
                visible = true;
            }

            return;
        }

        if (!visible) {
            return;
        }

        // Preparar el salto.
        if (preparandoSalto) {

            if (System.currentTimeMillis() - inicioPreparacion
                    >= tiempoPreparacion) {

                preparandoSalto = false;
                saltando = true;
                inicioSalto = System.currentTimeMillis();
                inicioX = x;
                inicioY = y;
            }

            return;
        }

        // Ejecutar el salto.
        if (saltando) {

            double progreso = (double) (System.currentTimeMillis() - inicioSalto)
                    / tiempoSalto;

            if (progreso >= 1) {
                progreso = 1;
                saltando = false;
                ultimoSalto = System.currentTimeMillis();
            }

            int nuevoX = (int) (inicioX + (destinoX - inicioX) * progreso);
            int nuevoY = (int) (inicioY + (destinoY - inicioY) * progreso);

            if (!mapa.hayColision(nuevoX, nuevoY, ancho, alto)) {
                x = nuevoX;
                y = nuevoY;
            }

            return;
        }

        // Preparar un salto cuando el jugador está cerca.
        if (distancia <= 65 &&
                System.currentTimeMillis() - ultimoSalto >= tiempoEsperaSalto) {

            preparandoSalto = true;
            inicioPreparacion = System.currentTimeMillis();

            destinoX = jugador.getCentroX() - ancho / 2;
            destinoY = jugador.getCentroY() - alto / 2;

            return;
        }

        // Perseguir al jugador.
        if (distancia > 0) {

            int dx = (int) Math.round(
                    (diferenciaX / distancia) * velocidad
            );

            int dy = (int) Math.round(
                    (diferenciaY / distancia) * velocidad
            );

            int nuevoX = x + dx;
            int nuevoY = y + dy;

            if (!mapa.hayColision(nuevoX, y, ancho, alto)) {
                x = nuevoX;
            }

            if (!mapa.hayColision(x, nuevoY, ancho, alto)) {
                y = nuevoY;
            }
        }
    }

    // Activar parálisis eléctrica.
    public void paralizar() {

        paralizada = true;
        inicioParalisis = System.currentTimeMillis();

        preparandoSalto = false;
        saltando = false;

        ultimoSalto = System.currentTimeMillis();
    }

    // Comprobar si continúa paralizada.
    public boolean estaParalizada() {

        if (paralizada &&
                System.currentTimeMillis() - inicioParalisis
                        >= duracionParalisis) {

            paralizada = false;
        }

        return paralizada;
    }

    // Comprobar si el salto golpea al jugador.
    public boolean comprobarImpacto(Jugador jugador) {

        if (estaParalizada()) {
            return false;
        }

        if (saltando &&
                getLimites().intersects(
                        new Rectangle(
                                jugador.getCentroX() - 15,
                                jugador.getCentroY() - 15,
                                30,
                                30
                        )
                )) {

            saltando = false;
            ultimoSalto = System.currentTimeMillis();

            return true;
        }

        return false;
    }

    public boolean estaVisible() {
        return visible;
    }

    public boolean estaViva() {
        return vida > 0;
    }

    public void recibirDanio(int cantidad) {
        vida -= cantidad;

        if (vida < 0) {
            vida = 0;
        }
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

        long tiempo = System.currentTimeMillis();

        int centroX = x + ancho / 2;
        int centroY = y + alto / 2;

        boolean electrica = estaParalizada();

        double movimiento = Math.sin(tiempo / 75.0) * 3;

        // Araña escondida.
        if (escondida) {
            g2.setColor(new Color(65, 45, 35));
            g2.fillOval(x, y, ancho, alto);
            g2.dispose();
            return;
        }

        // Resplandor según el estado.
        if (electrica) {
            g2.setColor(new Color(0, 220, 255, 75));
            g2.fillOval(x - 9, y - 9, ancho + 18, alto + 18);

        } else if (preparandoSalto) {
            g2.setColor(new Color(255, 120, 0, 85));
            g2.fillOval(x - 12, y - 12, ancho + 24, alto + 24);

        } else if (saltando) {
            g2.setColor(new Color(255, 40, 0, 100));
            g2.fillOval(x - 12, y - 12, ancho + 24, alto + 24);

        } else if (emergiendo) {
            g2.setColor(new Color(170, 0, 255, 65));
            g2.fillOval(x - 7, y - 7, ancho + 14, alto + 14);
        }

        // Patas largas.
        g2.setColor(electrica
                ? new Color(100, 220, 230)
                : new Color(25, 15, 30));

        g2.setStroke(new java.awt.BasicStroke(
                3.0f,
                java.awt.BasicStroke.CAP_ROUND,
                java.awt.BasicStroke.JOIN_ROUND
        ));

        for (int i = 0; i < 4; i++) {

            int inicioY = y + 7 + i * 7;
            int rodillaY = inicioY + (i % 2 == 0 ? -5 : 5);
            int movimientoPata = (int) movimiento;

            // Patas izquierdas.
            int rodillaIzqX = x - 7 - movimientoPata;
            int pieIzqX = x - 13 - movimientoPata;

            g2.drawLine(x + 10, inicioY, rodillaIzqX, rodillaY);
            g2.drawLine(rodillaIzqX, rodillaY, pieIzqX, rodillaY - 4);

            // Patas derechas.
            int rodillaDerX = x + ancho + 7 + movimientoPata;
            int pieDerX = x + ancho + 13 + movimientoPata;

            g2.drawLine(x + ancho - 10, inicioY, rodillaDerX, rodillaY);
            g2.drawLine(rodillaDerX, rodillaY, pieDerX, rodillaY - 4);
        }

        g2.setStroke(new java.awt.BasicStroke(1));

        // Sombra.
        g2.setColor(new Color(0, 0, 0, 130));
        g2.fillOval(x + 5, y + 10, ancho + 5, alto - 2);

        // Abdomen.
        g2.setColor(electrica
                ? new Color(30, 110, 125)
                : new Color(35, 20, 40));

        g2.fillOval(x + 7, y + 13, ancho - 8, alto - 7);

        // Detalles del abdomen.
        g2.setColor(electrica
                ? Color.CYAN
                : new Color(110, 35, 135));

        g2.drawArc(x + 10, y + 16, 17, 12, 20, 130);
        g2.drawLine(x + 17, y + 19, x + 22, y + 26);

        // Cabeza.
        g2.setColor(electrica
                ? new Color(70, 160, 175)
                : new Color(45, 25, 50));

        g2.fillOval(x + 9, y + 3, 18, 16);

        g2.setColor(new Color(130, 65, 155));
        g2.drawOval(x + 9, y + 3, 18, 16);

        // Ojos.
        if (electrica) {
            g2.setColor(Color.WHITE);
        } else if (preparandoSalto || saltando) {
            g2.setColor(Color.ORANGE);
        } else {
            g2.setColor(new Color(255, 0, 25));
        }

        g2.fillOval(x + 12, y + 8, 5, 5);
        g2.fillOval(x + 21, y + 8, 5, 5);

        // Brillo de los ojos.
        g2.setColor(Color.WHITE);
        g2.fillOval(x + 13, y + 8, 2, 2);
        g2.fillOval(x + 22, y + 8, 2, 2);

        // Mandíbulas.
        g2.setColor(new Color(180, 35, 50));
        g2.fillOval(x + 15, y + 17, 4, 4);
        g2.fillOval(x + 21, y + 17, 4, 4);

        // Efecto de aparición.
        if (emergiendo) {
            g2.setColor(new Color(210, 100, 255));
            g2.drawString("...", x + 12, y - 10);
        }

        // Preparación del salto.
        if (preparandoSalto) {
            g2.setColor(Color.YELLOW);
            g2.drawString("!", x + 15, y - 10);
        }

        // Salto.
        if (saltando) {
            g2.setColor(Color.ORANGE);
            g2.drawString("¡!", x + 12, y - 10);
        }

        // Parálisis.
        if (electrica) {
            g2.setColor(Color.WHITE);
            g2.drawString("Z", x + 15, y - 10);
        }

        // Vida.
        if (visible && !emergiendo) {
            g2.setColor(Color.WHITE);
            g2.drawString("" + vida, x + 10, y - 5);
        }

        g2.dispose();
    }
}
