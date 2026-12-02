
package spiderrun.mundo;

import java.awt.*;
import java.util.Random;

public class Mapa {

    private final int ancho = 800;
    private final int alto = 800;

    private boolean zonaFinal = false;
    private int nivelActual = 1;

    // Colores del escenario.
    private Color suelo;
    private Color pared;
    private Color borde;
    private Color detalle;
    private Color fondoInicio;
    private Color fondoFin;
    private Color textura;
    private Color grieta;
    private Color telarana;
    private Color luzPared;

    private Rectangle[] paredes = crearParedesNivel(1);

    public Mapa() {
        actualizarColores();
    }

    // Selecciona los colores según el nivel.
    private void actualizarColores() {

        if (nivelActual == 1) {

            // Laboratorio: tonos azulados y violetas.
            suelo = new Color(12, 10, 18);
            pared = new Color(38, 36, 45);
            borde = new Color(105, 45, 145);
            detalle = new Color(65, 25, 90);
            fondoInicio = new Color(19, 15, 25);
            fondoFin = new Color(7, 6, 13);
            textura = new Color(90, 75, 105, 35);
            grieta = new Color(75, 55, 85, 65);
            telarana = new Color(150, 80, 180, 115);
            luzPared = new Color(75, 65, 85);

        } else if (nivelActual == 2) {

            // Túneles: tonos verdes oscuros.
            suelo = new Color(9, 17, 13);
            pared = new Color(35, 48, 40);
            borde = new Color(55, 125, 75);
            detalle = new Color(25, 85, 50);
            fondoInicio = new Color(15, 28, 20);
            fondoFin = new Color(5, 10, 7);
            textura = new Color(90, 130, 95, 40);
            grieta = new Color(55, 105, 70, 75);
            telarana = new Color(80, 155, 105, 115);
            luzPared = new Color(75, 105, 80);

        } else {

            // Zona infestada: tonos rojizos.
            suelo = new Color(20, 9, 10);
            pared = new Color(52, 32, 33);
            borde = new Color(155, 45, 50);
            detalle = new Color(105, 30, 35);
            fondoInicio = new Color(32, 13, 15);
            fondoFin = new Color(9, 4, 6);
            textura = new Color(145, 75, 75, 40);
            grieta = new Color(120, 45, 50, 75);
            telarana = new Color(175, 65, 70, 125);
            luzPared = new Color(110, 65, 65);
        }
    }

    // Crea las paredes correspondientes a cada nivel.
    private Rectangle[] crearParedesNivel(int nivel) {

        if (nivel == 1) {
            return new Rectangle[]{
                    new Rectangle(100, 100, 220, 20),
                    new Rectangle(420, 100, 280, 20),
                    new Rectangle(100, 100, 20, 180),
                    new Rectangle(220, 180, 220, 20),
                    new Rectangle(500, 180, 20, 180),
                    new Rectangle(620, 180, 20, 160),
                    new Rectangle(180, 260, 180, 20),
                    new Rectangle(380, 280, 220, 20),
                    new Rectangle(80, 360, 220, 20),
                    new Rectangle(340, 360, 20, 160),
                    new Rectangle(440, 360, 220, 20),
                    new Rectangle(120, 460, 20, 180),
                    new Rectangle(200, 480, 180, 20),
                    new Rectangle(460, 460, 20, 180),
                    new Rectangle(560, 460, 180, 20),
                    new Rectangle(220, 600, 180, 20),
                    new Rectangle(540, 600, 20, 120),
                    new Rectangle(660, 580, 20, 140)
            };
        }

        if (nivel == 2) {
            return new Rectangle[]{
                    new Rectangle(80, 120, 240, 20),
                    new Rectangle(400, 120, 300, 20),
                    new Rectangle(160, 120, 20, 180),
                    new Rectangle(280, 220, 240, 20),
                    new Rectangle(580, 220, 20, 180),
                    new Rectangle(100, 340, 180, 20),
                    new Rectangle(360, 320, 20, 180),
                    new Rectangle(460, 380, 240, 20),
                    new Rectangle(180, 460, 220, 20),
                    new Rectangle(80, 560, 20, 140),
                    new Rectangle(300, 540, 20, 180),
                    new Rectangle(420, 520, 220, 20),
                    new Rectangle(680, 500, 20, 180),
                    new Rectangle(480, 660, 180, 20)
            };
        }

        return new Rectangle[]{
                new Rectangle(100, 100, 180, 20),
                new Rectangle(360, 100, 340, 20),
                new Rectangle(100, 100, 20, 200),
                new Rectangle(220, 200, 20, 180),
                new Rectangle(340, 180, 260, 20),
                new Rectangle(660, 180, 20, 220),
                new Rectangle(340, 300, 20, 180),
                new Rectangle(440, 300, 220, 20),
                new Rectangle(100, 440, 180, 20),
                new Rectangle(380, 440, 20, 180),
                new Rectangle(500, 420, 200, 20),
                new Rectangle(160, 560, 20, 160),
                new Rectangle(260, 600, 220, 20),
                new Rectangle(560, 540, 20, 180),
                new Rectangle(660, 620, 80, 20)
        };
    }

    // Cambia el escenario y su paleta de colores.
    public void setNivel(int nivel) {

        if (nivel < 1 || nivel > 3) {
            return;
        }

        nivelActual = nivel;
        zonaFinal = false;
        paredes = crearParedesNivel(nivel);
        actualizarColores();
    }

    public int getNivelActual() {
        return nivelActual;
    }

    public void setZonaFinal(boolean zonaFinal) {
        this.zonaFinal = zonaFinal;
    }

    public boolean estaEnZonaFinal() {
        return zonaFinal;
    }

    public void dibujar(Graphics g) {

        if (zonaFinal) {
            dibujarGuarida(g);
        } else {
            dibujarMapaNormal(g);
        }
    }

    // Dibuja el escenario principal.
    private void dibujarMapaNormal(Graphics g) {

        Graphics2D g2 = (Graphics2D) g.create();

        g2.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON
        );

        GradientPaint degradado = new GradientPaint(
                0, 0, fondoInicio,
                800, 800, fondoFin
        );

        g2.setPaint(degradado);
        g2.fillRect(0, 0, ancho, alto);

        // Textura del suelo.
        Random random = new Random(15);

        for (int i = 0; i < 220; i++) {

            int x = random.nextInt(760) + 20;
            int y = random.nextInt(760) + 20;
            int tamano = random.nextInt(4) + 2;

            g2.setColor(textura);
            g2.fillOval(x, y, tamano, tamano);
        }

        // Grietas decorativas.
        g2.setColor(grieta);

        g2.drawLine(40, 130, 65, 145);
        g2.drawLine(65, 145, 75, 165);

        g2.drawLine(420, 120, 445, 140);
        g2.drawLine(445, 140, 455, 160);

        g2.drawLine(290, 320, 310, 335);
        g2.drawLine(310, 335, 325, 355);

        g2.drawLine(650, 420, 675, 435);
        g2.drawLine(675, 435, 690, 455);

        g2.drawLine(450, 700, 475, 715);
        g2.drawLine(475, 715, 490, 735);

        // Paredes exteriores.
        dibujarPared(g2, 0, 0, 800, 20);
        dibujarPared(g2, 0, 780, 800, 20);
        dibujarPared(g2, 0, 0, 20, 800);
        dibujarPared(g2, 780, 0, 20, 800);

        // Paredes interiores del nivel actual.
        for (Rectangle p : paredes) {
            dibujarPared(g2, p.x, p.y, p.width, p.height);
        }

        // Telarañas decorativas.
        g2.setColor(telarana);

        dibujarTelarana(g2, 20, 20, 100);
        dibujarTelarana(g2, 680, 20, 100);
        dibujarTelarana(g2, 20, 680, 100);
        dibujarTelarana(g2, 680, 680, 100);

        dibujarTelarana(g2, 300, 300, 65);
        dibujarTelarana(g2, 620, 390, 65);
        dibujarTelarana(g2, 180, 700, 65);

        // Borde del escenario.
        g2.setColor(borde);
        g2.setStroke(new BasicStroke(3));
        g2.drawRect(1, 1, 797, 797);

        // Oscurecimiento de los bordes.
        g2.setColor(new Color(0, 0, 0, 65));
        g2.fillRect(0, 0, 800, 12);
        g2.fillRect(0, 788, 800, 12);
        g2.fillRect(0, 0, 12, 800);
        g2.fillRect(788, 0, 12, 800);

        g2.dispose();
    }

    // Paredes con volumen y bordes iluminados.
    private void dibujarPared(Graphics2D g, int x, int y,
                              int ancho, int alto) {

        g.setColor(new Color(8, 7, 12));
        g.fillRect(x, y, ancho, alto);

        g.setColor(pared);
        g.fillRect(x, y, ancho - 2, alto - 2);

        g.setColor(luzPared);
        g.drawLine(x, y, x + ancho - 2, y);

        g.setColor(detalle);
        g.drawLine(x, y + alto - 2,
                x + ancho - 2, y + alto - 2);

        Color bordePared = new Color(
                borde.getRed(),
                borde.getGreen(),
                borde.getBlue(),
                100
        );

        g.setColor(bordePared);
        g.drawRect(x, y, ancho - 2, alto - 2);
    }

    // Telaraña decorativa.
    private void dibujarTelarana(Graphics g, int x, int y, int tamano) {

        g.drawLine(x, y, x + tamano, y + tamano);
        g.drawLine(x + tamano, y, x, y + tamano);

        g.drawLine(x + tamano / 2, y,
                x + tamano / 2, y + tamano);

        g.drawLine(x, y + tamano / 2,
                x + tamano, y + tamano / 2);

        g.drawOval(x + 15, y + 15,
                tamano - 30, tamano - 30);

        g.drawOval(x + 30, y + 30,
                tamano - 60, tamano - 60);
    }

    // Dibuja la guarida del jefe final.
    private void dibujarGuarida(Graphics g) {

        Graphics2D g2 = (Graphics2D) g.create();

        g2.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON
        );

        GradientPaint degradado = new GradientPaint(
                0, 0, new Color(15, 5, 25),
                800, 800, new Color(3, 2, 8)
        );

        g2.setPaint(degradado);
        g2.fillRect(0, 0, 800, 800);

        // Círculos del suelo.
        g2.setStroke(new BasicStroke(3));

        g2.setColor(new Color(75, 20, 110, 90));
        g2.drawOval(100, 100, 600, 600);

        g2.setColor(new Color(110, 30, 155, 110));
        g2.drawOval(160, 160, 480, 480);

        g2.setColor(new Color(130, 35, 180, 100));
        g2.drawOval(220, 220, 360, 360);

        g2.setColor(new Color(35, 12, 50));
        g2.fillOval(250, 250, 300, 300);

        // Núcleo del suelo.
        g2.setColor(new Color(85, 20, 115, 90));
        g2.fillOval(315, 315, 170, 170);

        g2.setColor(new Color(160, 45, 200, 100));
        g2.drawOval(315, 315, 170, 170);

        // Marcas violetas.
        g2.setColor(new Color(125, 35, 165, 130));
        g2.setStroke(new BasicStroke(3));

        g2.drawLine(130, 400, 250, 400);
        g2.drawLine(550, 400, 670, 400);
        g2.drawLine(400, 130, 400, 250);
        g2.drawLine(400, 550, 400, 670);

        // Paredes exteriores.
        g2.setColor(new Color(25, 15, 35));

        g2.fillRect(0, 0, 800, 20);
        g2.fillRect(0, 780, 800, 20);
        g2.fillRect(0, 0, 20, 800);
        g2.fillRect(780, 0, 20, 800);

        // Borde luminoso.
        g2.setColor(new Color(155, 40, 200));
        g2.setStroke(new BasicStroke(3));
        g2.drawRect(1, 1, 797, 797);

        // Telarañas decorativas.
        g2.setColor(new Color(125, 55, 155, 150));

        dibujarTelarana(g2, 20, 20, 130);
        dibujarTelarana(g2, 650, 20, 130);
        dibujarTelarana(g2, 20, 650, 130);
        dibujarTelarana(g2, 650, 650, 130);

        g2.dispose();
    }

    // Comprueba las colisiones.
    public boolean hayColision(int x, int y, int ancho, int alto) {

        // Límites exteriores.
        if (x < 20 || y < 20 ||
                x + ancho > 780 || y + alto > 780) {
            return true;
        }

        if (zonaFinal) {
            return false;
        }

        Rectangle objeto = new Rectangle(x, y, ancho, alto);

        // Paredes interiores.
        for (Rectangle p : paredes) {

            if (objeto.intersects(p)) {
                return true;
            }
        }

        return false;
    }

    public boolean posicionValidaParaCaja(int x, int y) {
        return !hayColision(x, y, 35, 35);
    }
}
