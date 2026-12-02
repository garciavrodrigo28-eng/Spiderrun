
package spiderrun.entidades;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.BasicStroke;
import java.awt.Rectangle;
import java.awt.Polygon;
import java.util.List;
import spiderrun.mundo.Mapa;

public class AraniaMutante {

    private int x;
    private int y;

    private int ancho = 70;
    private int alto = 70;

    private int vida = 500;
    private int vidaMaxima = 500;

    private double velocidadX;
    private double velocidadY;

    private boolean cargando = false;
    private boolean preparandoEmbestida = false;
    private boolean recuperando = false;

    private long siguienteAtaque;
    private long finCarga;
    private long finPreparacion;
    private long finRecuperacion;
    private long ultimoDanio;
    private int tipoAtaque = 0;

    // ADVERTENCIA DE TELARAÑA
    private boolean preparandoTelarana = false;
    private long finAdvertencia;
    private int objetivoTelaranaX;
    private int objetivoTelaranaY;

    // DIRECCION DE LA EMBESTIDA
    private int objetivoEmbestidaX;
    private int objetivoEmbestidaY;

    public AraniaMutante(int x, int y) {
        this.x = x;
        this.y = y;

        siguienteAtaque = System.currentTimeMillis() + 2000;
    }

    public void actualizar(Jugador jugador, Mapa mapa,
                           List<ProyectilVeneno> venenos,
                           List<Telarana> telaranas) {

        if (!estaViva()) {
            return;
        }

        long ahora = System.currentTimeMillis();

        double diferenciaX = jugador.getCentroX() - (x + ancho / 2);
        double diferenciaY = jugador.getCentroY() - (y + alto / 2);

        double distancia = Math.hypot(diferenciaX, diferenciaY);

        // TERMINAR LA PREPARACION DE LA EMBESTIDA
        if (preparandoEmbestida && ahora >= finPreparacion) {

            preparandoEmbestida = false;
            cargando = true;

            finCarga = ahora + 650;
        }

        // MOVIMIENTO DEL JEFE
        if (cargando) {

            mover(mapa, velocidadX, velocidadY);

            if (ahora >= finCarga) {

                cargando = false;
                recuperando = true;

                finRecuperacion = ahora + 600;
            }

        } else if (recuperando) {

            if (ahora >= finRecuperacion) {
                recuperando = false;
            }

        } else if (!preparandoEmbestida && distancia > 0) {

            double direccionX = diferenciaX / distancia;
            double direccionY = diferenciaY / distancia;

            mover(mapa, direccionX * 1.3, direccionY * 1.3);
        }

        // TERMINAR ADVERTENCIA DE TELARAÑA
        if (preparandoTelarana && ahora >= finAdvertencia) {

            telaranas.add(new Telarana(
                    objetivoTelaranaX - 45,
                    objetivoTelaranaY - 45
            ));

            preparandoTelarana = false;
        }

        // ATAQUES ESPECIALES
        if (!cargando && !preparandoEmbestida
                && !recuperando && ahora >= siguienteAtaque
                && !preparandoTelarana) {

            if (tipoAtaque == 0) {

                // ATAQUE DE VENENO
                venenos.add(new ProyectilVeneno(
                        x + ancho / 2,
                        y + alto / 2,
                        jugador.getCentroX(),
                        jugador.getCentroY()
                ));

            } else if (tipoAtaque == 1) {

                // ADVERTENCIA DE TELARAÑA
                objetivoTelaranaX = jugador.getCentroX();
                objetivoTelaranaY = jugador.getCentroY();

                preparandoTelarana = true;
                finAdvertencia = ahora + 1000;

            } else {

                // PREPARACION DE LA EMBESTIDA
                if (distancia > 0) {

                    objetivoEmbestidaX = jugador.getCentroX();
                    objetivoEmbestidaY = jugador.getCentroY();

                    velocidadX = (diferenciaX / distancia) * 5;
                    velocidadY = (diferenciaY / distancia) * 5;

                    preparandoEmbestida = true;
                    finPreparacion = ahora + 700;
                }
            }

            tipoAtaque++;

            if (tipoAtaque > 2) {
                tipoAtaque = 0;
            }

            siguienteAtaque = ahora + 2500;
        }

        // DAÑO POR CONTACTO O EMBESTIDA
        if (getLimites().intersects(
                new Rectangle(
                        jugador.getCentroX() - 17,
                        jugador.getCentroY() - 17,
                        34, 34
                ))) {

            if (ahora - ultimoDanio >= 1000) {

                jugador.recibirDanio(cargando ? 25 : 10);
                ultimoDanio = ahora;
            }
        }
    }

    private void mover(Mapa mapa, double dx, double dy) {

        int nuevoX = (int) (x + dx);
        int nuevoY = (int) (y + dy);

        if (!mapa.hayColision(nuevoX, y, ancho, alto)) {
            x = nuevoX;
        }

        if (!mapa.hayColision(x, nuevoY, ancho, alto)) {
            y = nuevoY;
        }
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

    public int getVida() {
        return vida;
    }

    public int getVidaMaxima() {
        return vidaMaxima;
    }

    // DIBUJAR AL JEFE
    public void dibujar(Graphics g) {

        if (!estaViva()) {
            return;
        }

        Graphics2D g2 = (Graphics2D) g.create();

        long tiempo = System.currentTimeMillis();

        // ANIMACION DEL NUCLEO
        int pulso = (int) (Math.sin(tiempo / 120.0) * 5);

        // AURA EXTERIOR
        g2.setColor(new Color(120, 0, 180, 35));
        g2.fillOval(x - 35, y - 35, 140, 140);

        g2.setColor(new Color(180, 0, 220, 45));
        g2.fillOval(x - 23, y - 23, 116, 116);

        // ADVERTENCIA DE TELARAÑA
        if (preparandoTelarana) {

            long tiempoRestante = finAdvertencia - tiempo;
            boolean visible = (tiempoRestante / 150) % 2 == 0;

            if (visible) {

                g2.setColor(new Color(180, 0, 255, 65));
                g2.fillOval(
                        objetivoTelaranaX - 45,
                        objetivoTelaranaY - 45,
                        90, 90
                );

                g2.setColor(new Color(210, 50, 255, 220));
                g2.setStroke(new BasicStroke(3));

                g2.drawOval(
                        objetivoTelaranaX - 45,
                        objetivoTelaranaY - 45,
                        90, 90
                );

                g2.drawLine(
                        objetivoTelaranaX - 45,
                        objetivoTelaranaY,
                        objetivoTelaranaX + 45,
                        objetivoTelaranaY
                );

                g2.drawLine(
                        objetivoTelaranaX,
                        objetivoTelaranaY - 45,
                        objetivoTelaranaX,
                        objetivoTelaranaY + 45
                );
            }
        }

        // PREPARACION DE LA EMBESTIDA
        if (preparandoEmbestida) {

            g2.setStroke(new BasicStroke(
                    5,
                    BasicStroke.CAP_ROUND,
                    BasicStroke.JOIN_ROUND
            ));

            g2.setColor(new Color(255, 0, 0, 90));

            g2.drawLine(
                    x + ancho / 2,
                    y + alto / 2,
                    objetivoEmbestidaX,
                    objetivoEmbestidaY
            );

            g2.setColor(Color.RED);
            g2.fillOval(
                    objetivoEmbestidaX - 9,
                    objetivoEmbestidaY - 9,
                    18, 18
            );

            g2.setColor(Color.WHITE);
            g2.drawString("¡PREPARANDO ATAQUE!", x - 15, y - 25);
        }

        // RASTRO DURANTE LA EMBESTIDA
        if (cargando) {

            g2.setStroke(new BasicStroke(
                    18,
                    BasicStroke.CAP_ROUND,
                    BasicStroke.JOIN_ROUND
            ));

            g2.setColor(new Color(255, 0, 0, 65));

            g2.drawLine(
                    x + ancho / 2,
                    y + alto / 2,
                    x + ancho / 2 - (int) (velocidadX * 4),
                    y + alto / 2 - (int) (velocidadY * 4)
            );

            g2.setStroke(new BasicStroke(7));
            g2.setColor(new Color(255, 40, 40, 130));

            g2.drawLine(
                    x + ancho / 2,
                    y + alto / 2,
                    x + ancho / 2 - (int) (velocidadX * 3),
                    y + alto / 2 - (int) (velocidadY * 3)
            );
        }

        // SOMBRA
        g2.setColor(new Color(0, 0, 0, 150));
        g2.fillOval(x - 22, y + 15, 115, 78);

        // PATAS
        g2.setStroke(new BasicStroke(
                9,
                BasicStroke.CAP_ROUND,
                BasicStroke.JOIN_ROUND
        ));

        g2.setColor(new Color(12, 5, 20));

        // PATAS IZQUIERDAS
        g2.drawLine(x + 12, y + 20, x - 15, y - 8);
        g2.drawLine(x - 15, y - 8, x - 30, y + 5);

        g2.drawLine(x + 8, y + 32, x - 28, y + 25);
        g2.drawLine(x - 28, y + 25, x - 42, y + 42);

        g2.drawLine(x + 12, y + 48, x - 20, y + 72);
        g2.drawLine(x - 20, y + 72, x - 35, y + 62);

        g2.drawLine(x + 25, y + 58, x + 5, y + 88);
        g2.drawLine(x + 5, y + 88, x - 10, y + 88);

        // PATAS DERECHAS
        g2.drawLine(x + 58, y + 20, x + 85, y - 8);
        g2.drawLine(x + 85, y - 8, x + 100, y + 5);

        g2.drawLine(x + 62, y + 32, x + 98, y + 25);
        g2.drawLine(x + 98, y + 25, x + 112, y + 42);

        g2.drawLine(x + 58, y + 48, x + 90, y + 72);
        g2.drawLine(x + 90, y + 72, x + 105, y + 62);

        g2.drawLine(x + 45, y + 58, x + 65, y + 88);
        g2.drawLine(x + 65, y + 88, x + 80, y + 88);

        // DETALLES VIOLETAS DE LAS PATAS
        g2.setStroke(new BasicStroke(3));
        g2.setColor(new Color(145, 35, 190));

        g2.drawLine(x + 12, y + 20, x - 15, y - 8);
        g2.drawLine(x + 8, y + 32, x - 28, y + 25);
        g2.drawLine(x + 12, y + 48, x - 20, y + 72);
        g2.drawLine(x + 25, y + 58, x + 5, y + 88);

        g2.drawLine(x + 58, y + 20, x + 85, y - 8);
        g2.drawLine(x + 62, y + 32, x + 98, y + 25);
        g2.drawLine(x + 58, y + 48, x + 90, y + 72);
        g2.drawLine(x + 45, y + 58, x + 65, y + 88);

        // CUERPO PRINCIPAL
        g2.setColor(new Color(12, 5, 18));
        g2.fillOval(x - 8, y - 8, 86, 86);

        // BORDE DEL CUERPO
        g2.setColor(new Color(115, 20, 155));
        g2.setStroke(new BasicStroke(4));
        g2.drawOval(x - 8, y - 8, 86, 86);

        // ARMADURA INTERIOR
        g2.setColor(new Color(45, 10, 65));
        g2.fillOval(x + 1, y + 1, 68, 68);

        // PLACAS DE ARMADURA
        g2.setColor(new Color(90, 20, 125));

        g2.fillOval(x + 5, y - 3, 25, 25);
        g2.fillOval(x + 40, y - 3, 25, 25);
        g2.fillOval(x - 3, y + 42, 25, 25);
        g2.fillOval(x + 48, y + 42, 25, 25);

        // DETALLES DE LAS PLACAS
        g2.setColor(new Color(160, 45, 195));
        g2.setStroke(new BasicStroke(2));

        g2.drawOval(x + 5, y - 3, 25, 25);
        g2.drawOval(x + 40, y - 3, 25, 25);
        g2.drawOval(x - 3, y + 42, 25, 25);
        g2.drawOval(x + 48, y + 42, 25, 25);

        // NUCLEO CENTRAL
        g2.setColor(new Color(100, 0, 15));
        g2.fillOval(x + 12 - pulso / 2, y + 12 - pulso / 2,
                46 + pulso, 46 + pulso);

        g2.setColor(new Color(190, 0, 30));
        g2.fillOval(x + 19, y + 19, 34, 34);

        g2.setColor(new Color(255, 30, 55));
        g2.fillOval(x + 24, y + 23, 24, 24);

        g2.setColor(Color.WHITE);
        g2.fillOval(x + 30, y + 27, 8, 8);

        // BRILLO EXTRA AL PREPARAR LA EMBESTIDA
        if (preparandoEmbestida) {

            g2.setColor(new Color(255, 0, 0, 90));
            g2.fillOval(x + 10, y + 10, 50, 50);

            g2.setColor(Color.RED);
            g2.fillOval(x + 22, y + 22, 27, 27);

            g2.setColor(Color.WHITE);
            g2.fillOval(x + 30, y + 29, 10, 10);
        }

        // OJOS
        g2.setColor(new Color(90, 0, 0));

        g2.fillOval(x + 7, y + 10, 15, 15);
        g2.fillOval(x + 48, y + 10, 15, 15);

        g2.fillOval(x + 2, y + 28, 12, 12);
        g2.fillOval(x + 56, y + 28, 12, 12);

        g2.fillOval(x + 17, y + 2, 12, 12);
        g2.fillOval(x + 41, y + 2, 12, 12);

        // BRILLO DE LOS OJOS
        g2.setColor(Color.RED);

        g2.fillOval(x + 10, y + 12, 8, 8);
        g2.fillOval(x + 51, y + 12, 8, 8);

        g2.fillOval(x + 4, y + 30, 7, 7);
        g2.fillOval(x + 59, y + 30, 7, 7);

        g2.fillOval(x + 19, y + 4, 7, 7);
        g2.fillOval(x + 43, y + 4, 7, 7);

        // COLMILLOS
        g2.setColor(new Color(220, 220, 220));

        Polygon colmilloIzquierdo = new Polygon();
        colmilloIzquierdo.addPoint(x + 15, y + 48);
        colmilloIzquierdo.addPoint(x + 28, y + 48);
        colmilloIzquierdo.addPoint(x + 25, y + 68);

        Polygon colmilloDerecho = new Polygon();
        colmilloDerecho.addPoint(x + 42, y + 48);
        colmilloDerecho.addPoint(x + 55, y + 48);
        colmilloDerecho.addPoint(x + 45, y + 68);

        g2.fillPolygon(colmilloIzquierdo);
        g2.fillPolygon(colmilloDerecho);

        // CONTORNO DURANTE LA EMBESTIDA
        if (cargando) {

            g2.setColor(new Color(255, 20, 30));
            g2.setStroke(new BasicStroke(4));

            g2.drawOval(x - 12, y - 12, ancho + 24, alto + 24);

            g2.setColor(Color.RED);
            g2.drawString("¡ATAQUE!", x + 5, y - 20);
        }

        // RECUPERACION
        if (recuperando) {

            g2.setColor(new Color(255, 120, 30));
            g2.drawString("RECUPERANDO...", x - 15, y - 20);
        }

        g2.dispose();
    }
}
