
package spiderrun.interfaz;

import spiderrun.entidades.Jugador;
import spiderrun.entidades.Arania;
import spiderrun.entidades.Proyectil;
import spiderrun.entidades.Telarana;
import spiderrun.entidades.AraniaEmboscadora;
import spiderrun.entidades.AraniaMutante;
import spiderrun.entidades.ProyectilVeneno;
import spiderrun.entidades.Arma;
import spiderrun.entidades.Caja;
import spiderrun.entidades.AraniaAtrapadora;
import spiderrun.entidades.ProyectilTelarana;
import spiderrun.mundo.Mapa;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.Random;

public class PanelJuego extends JPanel
        implements MouseMotionListener, MouseListener {

    private Mapa mapa;
    private Jugador jugador;
    private Arma arma = new Arma();

    private String nombreJugador;
    private int puntuacion = 0;
    private boolean pantallaFinalMostrada = false;

    private int nivelActual = 1;

    private Caja cajaEnApertura = null;
    private boolean teclaEPresionada = false;

    private List<Proyectil> proyectiles = new ArrayList<>();
    private List<ProyectilVeneno> venenos = new ArrayList<>();

    private List<Arania> aranas = new ArrayList<>();
    private List<Telarana> telaranas = new ArrayList<>();

    private List<AraniaEmboscadora> emboscadoras =
            new ArrayList<>();

    private List<AraniaAtrapadora> atrapadoras =
            new ArrayList<>();

    private List<ProyectilTelarana> proyectilesTelarana =
            new ArrayList<>();

    private long ultimaAparicionAtrapadoras = 0;

    private final long INTERVALO_APARICION_ATRAPADORAS = 15000;

    private List<Caja> cajas = new ArrayList<>();

    private List<Rectangle> posicionesEnemigos =
            new ArrayList<>();

    private Set<String> teclasPresionadas = new HashSet<>();

    private boolean disparando = false;
    private long ultimoDisparo = 0;

    private Timer temporizador;

    private int mouseX;
    private int mouseY;

    private String mensajeRecompensa = "";
    private long tiempoMensaje = 0;

    private AraniaMutante jefe = null;

    private boolean animacionMuerteJefe = false;
    private boolean victoriaJefe = false;
    private long inicioMuerteJefe = 0;
    private final int DURACION_MUERTE_JEFE = 3000;

    private boolean portalVisible = false;
    private boolean zonaFinal = false;

    private int PORTAL_X = 700;
    private int PORTAL_Y = 700;

    private final int PORTAL_ANCHO = 60;
    private final int PORTAL_ALTO = 60;

    public PanelJuego() {
        this("Jugador");
    }

    public PanelJuego(String nombreJugador) {

        this.nombreJugador = nombreJugador;

        mapa = new Mapa();
        jugador = new Jugador(50, 50);

        setPreferredSize(new Dimension(800, 800));
        setFocusable(true);

        addMouseMotionListener(this);
        addMouseListener(this);

        configurarTeclas();

        cargarNivel(3);

        temporizador = new Timer(16, e -> actualizarJuego());
        temporizador.start();
    }

    // Prepara cada nivel con sus enemigos y cajas.
    private void cargarNivel(int nivel) {

        nivelActual = nivel;

        mapa.setNivel(nivel);

        zonaFinal = false;
        portalVisible = false;

        jefe = null;

        aranas.clear();
        emboscadoras.clear();
        atrapadoras.clear();
        proyectilesTelarana.clear();
        telaranas.clear();
        proyectiles.clear();
        venenos.clear();
        cajas.clear();
        posicionesEnemigos.clear();

        cajaEnApertura = null;
        teclaEPresionada = false;

        disparando = false;

        actualizarPosicionPortal();

        generarEnemigosNivel();

        generarCajas();
    }

    // Cada nivel tiene una ubicación diferente para su portal.
    private void actualizarPosicionPortal() {

        if (nivelActual == 1) {

            PORTAL_X = 700;
            PORTAL_Y = 700;

        } else if (nivelActual == 2) {

            PORTAL_X = 50;
            PORTAL_Y = 700;

        } else {

            PORTAL_X = 700;
            PORTAL_Y = 50;
        }
    }

    // Aumenta la cantidad de enemigos progresivamente.
    private void generarEnemigosNivel() {

        int cantidadNormales = 3 + nivelActual;
        int cantidadEmboscadoras = 1 + nivelActual;

        Random random = new Random();

        for (int i = 0; i < cantidadNormales; i++) {

            Rectangle posicion = buscarPosicionEnemigo(random);

            if (posicion != null) {

                aranas.add(new Arania(
                        posicion.x,
                        posicion.y
                ));

                posicionesEnemigos.add(posicion);
            }
        }

        for (int i = 0; i < cantidadEmboscadoras; i++) {

            Rectangle posicion = buscarPosicionEnemigo(random);

            if (posicion != null) {

                emboscadoras.add(new AraniaEmboscadora(
                        posicion.x,
                        posicion.y
                ));

                posicionesEnemigos.add(posicion);
            }
        }
    }

    // Busca lugares libres para colocar enemigos.
    private Rectangle buscarPosicionEnemigo(Random random) {

        Rectangle portal = new Rectangle(
                PORTAL_X - 15,
                PORTAL_Y - 15,
                PORTAL_ANCHO + 30,
                PORTAL_ALTO + 30
        );

        for (int intento = 0; intento < 1000; intento++) {

            int x = 30 + random.nextInt(700);
            int y = 30 + random.nextInt(700);

            Rectangle nuevo = new Rectangle(x, y, 50, 50);

            if (mapa.hayColision(x, y, 50, 50)) {
                continue;
            }

            if (nuevo.intersects(portal)) {
                continue;
            }

            double distanciaJugador = Math.hypot(
                    jugador.getCentroX() - nuevo.getCenterX(),
                    jugador.getCentroY() - nuevo.getCenterY()
            );

            if (distanciaJugador < 180) {
                continue;
            }

            boolean ocupado = false;

            for (Rectangle posicion : posicionesEnemigos) {

                if (nuevo.intersects(posicion)) {
                    ocupado = true;
                    break;
                }
            }

            if (!ocupado) {
                return nuevo;
            }
        }

        return null;
    }

    private void generarCajas() {

        for (int i = 0; i < 8; i++) {
            crearCajaAleatoria(false);
        }

        for (int i = 0; i < 2; i++) {
            crearCajaAleatoria(true);
        }
    }

    private void crearCajaAleatoria(boolean especial) {

        Random random = new Random();

        for (int intento = 0; intento < 500; intento++) {

            int x = 25 + random.nextInt(721);
            int y = 25 + random.nextInt(721);

            Rectangle nuevaCaja = new Rectangle(x, y, 35, 35);

            if (!mapa.posicionValidaParaCaja(x, y)) {
                continue;
            }

            if (nuevaCaja.intersects(
                    new Rectangle(
                            jugador.getCentroX() - 35,
                            jugador.getCentroY() - 35,
                            70,
                            70))) {
                continue;
            }

            if (nuevaCaja.intersects(
                    new Rectangle(
                            PORTAL_X - 10,
                            PORTAL_Y - 10,
                            PORTAL_ANCHO + 20,
                            PORTAL_ALTO + 20))) {
                continue;
            }

            boolean ocupado = false;

            for (Caja caja : cajas) {

                if (nuevaCaja.intersects(caja.getLimites())) {
                    ocupado = true;
                    break;
                }
            }

            if (ocupado) {
                continue;
            }

            for (Rectangle posicion : posicionesEnemigos) {

                if (nuevaCaja.intersects(posicion)) {
                    ocupado = true;
                    break;
                }
            }

            if (ocupado) {
                continue;
            }

            cajas.add(new Caja(x, y, especial));
            return;
        }
    }

    private void configurarTeclas() {

        String[] teclas = {
                "W", "A", "S", "D",
                "UP", "DOWN", "LEFT", "RIGHT"
        };

        for (String tecla : teclas) {

            getInputMap(WHEN_IN_FOCUSED_WINDOW)
                    .put(KeyStroke.getKeyStroke("pressed " + tecla), tecla);

            getInputMap(WHEN_IN_FOCUSED_WINDOW)
                    .put(KeyStroke.getKeyStroke("released " + tecla),
                            tecla + "_UP");

            getActionMap().put(tecla, new AbstractAction() {

                public void actionPerformed(ActionEvent e) {
                    teclasPresionadas.add(tecla);
                }
            });

            getActionMap().put(tecla + "_UP", new AbstractAction() {

                public void actionPerformed(ActionEvent e) {
                    teclasPresionadas.remove(tecla);
                }
            });
        }

        getInputMap(WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke("pressed E"), "ABRIR_CAJA");

        getInputMap(WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke("released E"), "CANCELAR_CAJA");

        getActionMap().put("ABRIR_CAJA", new AbstractAction() {

            public void actionPerformed(ActionEvent e) {

                if (!teclaEPresionada) {
                    teclaEPresionada = true;
                    iniciarAperturaCaja();
                }
            }
        });

        getActionMap().put("CANCELAR_CAJA", new AbstractAction() {

            public void actionPerformed(ActionEvent e) {

                teclaEPresionada = false;

                if (cajaEnApertura != null) {
                    cajaEnApertura.cancelarApertura();
                    cajaEnApertura = null;
                }
            }
        });

        getInputMap(WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke("pressed SPACE"), "ESCAPAR");

        getActionMap().put("ESCAPAR", new AbstractAction() {

            public void actionPerformed(ActionEvent e) {
                jugador.intentarEscapar();
            }
        });

        getInputMap(WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke("pressed R"), "RECARGAR");

        getActionMap().put("RECARGAR", new AbstractAction() {

            public void actionPerformed(ActionEvent e) {
                arma.recargar();
            }
        });
    }

    private void actualizarJuego() {

        if (jugador.getVida() <= 0) {

            mostrarPantallaFinal(false);
            repaint();
            return;
        }

        if (animacionMuerteJefe) {

            long tiempo = System.currentTimeMillis() - inicioMuerteJefe;

            if (tiempo >= DURACION_MUERTE_JEFE) {
                animacionMuerteJefe = false;
                victoriaJefe = true;
                mostrarPantallaFinal(true);
            }

            repaint();
            return;
        }

        int dx = 0;
        int dy = 0;

        if (teclasPresionadas.contains("W") ||
                teclasPresionadas.contains("UP")) {
            dy--;
        }

        if (teclasPresionadas.contains("S") ||
                teclasPresionadas.contains("DOWN")) {
            dy++;
        }

        if (teclasPresionadas.contains("A") ||
                teclasPresionadas.contains("LEFT")) {
            dx--;
        }

        if (teclasPresionadas.contains("D") ||
                teclasPresionadas.contains("RIGHT")) {
            dx++;
        }

        jugador.mover(dx, dy, mapa, cajas);

        if (!zonaFinal) {

            actualizarAranasNormales();
            actualizarAranasEmboscadoras();

            aranas.removeIf(a -> !a.estaViva());
            emboscadoras.removeIf(a -> !a.estaViva());

            comprobarAparicionPortal();
            comprobarEntradaPortal();
        }

        if (zonaFinal && jefe != null && jefe.estaViva()) {

            jefe.actualizar(
                    jugador,
                    mapa,
                    venenos,
                    telaranas
            );

            actualizarAtrapadoras();
        }

        for (ProyectilVeneno veneno : venenos) {

            veneno.actualizar(mapa);

            if (veneno.estaActivo() &&
                    veneno.colisionaCon(jugador)) {

                jugador.recibirDanio(15);
                veneno.desactivar();
            }
        }

        venenos.removeIf(v -> !v.estaActivo());

        for (Telarana telarana : telaranas) {
            telarana.actualizar();
        }

        telaranas.removeIf(t -> !t.estaActiva());

        boolean sobreTelarana = false;

        for (Telarana telarana : telaranas) {

            if (telarana.afectaJugador(jugador)) {
                sobreTelarana = true;
                break;
            }
        }

        if (!jugador.estaAtrapado()) {

            if (sobreTelarana) {
                jugador.aplicarTelarana();
            } else {
                jugador.quitarTelarana();
            }
        }

        arma.actualizar();

        if (disparando &&
                System.currentTimeMillis() - ultimoDisparo >= 250) {

            if (arma.disparar()) {
                crearProyectil();
            }
        }

        for (Proyectil proyectil : proyectiles) {

            proyectil.actualizar(mapa);

            if (!proyectil.estaActivo()) {
                continue;
            }

            if (!zonaFinal) {

                for (Arania arania : aranas) {

                    if (arania.estaViva() &&
                            proyectil.colisionaCon(arania)) {

                        arania.recibirDanio(10);
                        arania.paralizar();

                        if (!arania.estaViva()) {
                            puntuacion += 100;
                        }

                        proyectil.desactivar();
                        break;
                    }
                }

                if (proyectil.estaActivo()) {

                    for (AraniaEmboscadora arania : emboscadoras) {

                        if (arania.estaViva() &&
                                arania.estaVisible() &&
                                proyectil.colisionaCon(arania)) {

                            arania.recibirDanio(10);
                            arania.paralizar();

                            if (!arania.estaViva()) {
                                puntuacion += 200;
                            }

                            proyectil.desactivar();
                            break;
                        }
                    }
                }
            }

            else if (zonaFinal) {

                // Las balas también pueden eliminar atrapadoras.
                for (AraniaAtrapadora atrapadora : atrapadoras) {

                    if (atrapadora.estaViva() &&
                            proyectil.colisionaCon(atrapadora)) {

                        atrapadora.recibirDanio(10);

                        if (!atrapadora.estaViva()) {
                            puntuacion += 150;
                        }

                        proyectil.desactivar();
                        break;
                    }
                }

                // Si no golpeó una atrapadora, puede golpear al jefe.
                if (proyectil.estaActivo() &&
                        jefe != null && jefe.estaViva()) {

                    if (proyectil.colisionaCon(jefe)) {

                        jefe.recibirDanio(10);

                        if (!jefe.estaViva()) {
                            puntuacion += 1000;
                        }

                        proyectil.desactivar();
                    }
                }
            }
        }

        proyectiles.removeIf(p -> !p.estaActivo());

        // Al morir el jefe desaparecen las atrapadoras.
        if (zonaFinal && jefe != null &&
                !jefe.estaViva() &&
                !animacionMuerteJefe &&
                !victoriaJefe) {

            atrapadoras.clear();
            proyectilesTelarana.clear();

            animacionMuerteJefe = true;
            inicioMuerteJefe = System.currentTimeMillis();
        }

        if (!zonaFinal) {
            actualizarAperturaCaja();
        }

        repaint();
    }

    // Genera dos arañas atrapadoras cada 15 segundos.
    private void actualizarAtrapadoras() {

        if (jefe == null || !jefe.estaViva()) {
            return;
        }

        long ahora = System.currentTimeMillis();

        if (ahora - ultimaAparicionAtrapadoras >=
                INTERVALO_APARICION_ATRAPADORAS) {

            generarAtrapadoras();

            ultimaAparicionAtrapadoras = ahora;
        }

        // Cada araña dispara hacia el jugador.
        for (AraniaAtrapadora atrapadora : atrapadoras) {

            if (atrapadora.estaViva() &&
                    atrapadora.puedeDisparar()) {

                ProyectilTelarana nuevo =
                        atrapadora.disparar(jugador);

                if (nuevo != null) {
                    proyectilesTelarana.add(nuevo);
                }
            }
        }

        // Actualiza las telarañas y comprueba los impactos.
        for (ProyectilTelarana proyectil : proyectilesTelarana) {

            proyectil.actualizar(mapa);

            if (proyectil.estaActivo() &&
                    proyectil.colisionaCon(jugador)) {

                jugador.inmovilizarTemporalmente();
                proyectil.desactivar();
            }
        }

        atrapadoras.removeIf(a -> !a.estaViva());
        proyectilesTelarana.removeIf(p -> !p.estaActivo());
    }

    // Coloca dos atrapadoras en lugares separados del jugador y del jefe.
    private void generarAtrapadoras() {

        Random random = new Random();

        int creadas = 0;

        for (int intento = 0; intento < 150 && creadas < 2; intento++) {

            int x = 40 + random.nextInt(700);
            int y = 40 + random.nextInt(700);

            Rectangle nueva = new Rectangle(x, y, 32, 28);

            double distanciaJugador = Math.hypot(
                    jugador.getCentroX() - nueva.getCenterX(),
                    jugador.getCentroY() - nueva.getCenterY()
            );

            if (distanciaJugador < 180) {
                continue;
            }

            if (jefe != null &&
                    nueva.intersects(jefe.getLimites())) {
                continue;
            }

            boolean ocupado = false;

            for (AraniaAtrapadora atrapadora : atrapadoras) {

                if (nueva.intersects(atrapadora.getLimites())) {
                    ocupado = true;
                    break;
                }
            }

            if (ocupado) {
                continue;
            }

            atrapadoras.add(new AraniaAtrapadora(x, y));
            creadas++;
        }
    }

    private void mostrarPantallaFinal(boolean victoria) {

        if (pantallaFinalMostrada) {
            return;
        }

        pantallaFinalMostrada = true;
        temporizador.stop();

        PantallaFinal.mostrar(
                this,
                nombreJugador,
                puntuacion,
                victoria
        );

        repaint();
    }

    private void actualizarAranasNormales() {

        for (Arania arania : aranas) {

            arania.perseguir(jugador, mapa);

            if (arania.actualizarAtaque(jugador)) {

                jugador.recibirDanio(10);

                if (jugador.estaRalentizado()) {

                    jugador.atrapar();

                } else {

                    jugador.aplicarTelarana();

                    telaranas.add(new Telarana(
                            jugador.getCentroX() - 27,
                            jugador.getCentroY() - 27
                    ));
                }
            }
        }
    }

    private void actualizarAranasEmboscadoras() {

        for (AraniaEmboscadora arania : emboscadoras) {

            arania.actualizar(jugador, mapa);

            if (arania.comprobarImpacto(jugador)) {
                jugador.recibirDanio(20);
            }
        }
    }

    // El portal aparece cuando no quedan enemigos.
    private void comprobarAparicionPortal() {

        if (aranas.isEmpty() && emboscadoras.isEmpty()) {
            portalVisible = true;
        }
    }

    private void comprobarEntradaPortal() {

        if (!portalVisible || zonaFinal) {
            return;
        }

        Rectangle portal = new Rectangle(
                PORTAL_X,
                PORTAL_Y,
                PORTAL_ANCHO,
                PORTAL_ALTO
        );

        Rectangle limitesJugador = new Rectangle(
                jugador.getCentroX() - 17,
                jugador.getCentroY() - 17,
                34,
                34
        );

        if (portal.intersects(limitesJugador)) {

            if (nivelActual < 3) {
                avanzarNivel();
            } else {
                entrarGuarida();
            }
        }
    }

    // Pasa al siguiente mapa sin reiniciar la partida.
    private void avanzarNivel() {

        int siguienteNivel = nivelActual + 1;

        cargarNivel(siguienteNivel);

        mensajeRecompensa = "¡NIVEL " + siguienteNivel + "!";
        tiempoMensaje = System.currentTimeMillis();
    }

    private void entrarGuarida() {

        zonaFinal = true;
        portalVisible = false;

        mapa.setZonaFinal(true);

        cajas.clear();
        aranas.clear();
        emboscadoras.clear();
        atrapadoras.clear();
        proyectilesTelarana.clear();
        telaranas.clear();

        proyectiles.clear();
        venenos.clear();

        posicionesEnemigos.clear();

        cajaEnApertura = null;
        teclaEPresionada = false;

        jefe = new AraniaMutante(430, 250);

        // El primer grupo aparece después de 15 segundos.
        ultimaAparicionAtrapadoras = System.currentTimeMillis();

        mensajeRecompensa = "¡HAS ENTRADO EN LA GUARIDA!";
        tiempoMensaje = System.currentTimeMillis();
    }

    private void crearProyectil() {

        Proyectil nuevo = new Proyectil(
                jugador.getCentroX(),
                jugador.getCentroY(),
                mouseX,
                mouseY
        );

        proyectiles.add(nuevo);

        ultimoDisparo = System.currentTimeMillis();
    }

    @Override
    protected void paintComponent(Graphics g) {

        super.paintComponent(g);

        mapa.dibujar(g);

        if (!zonaFinal) {

            for (Caja caja : cajas) {
                caja.dibujar(g);
            }

            for (Arania arania : aranas) {
                arania.dibujar(g);
            }

            for (AraniaEmboscadora arania : emboscadoras) {
                arania.dibujar(g);
            }

            if (portalVisible) {
                dibujarPortal(g);
            }
        }

        for (Telarana telarana : telaranas) {
            telarana.dibujar(g);
        }

        if (zonaFinal && jefe != null) {

            jefe.dibujar(g);
            dibujarVidaJefe(g);

            for (AraniaAtrapadora atrapadora : atrapadoras) {
                atrapadora.dibujar(g);
            }

            for (ProyectilTelarana proyectil : proyectilesTelarana) {
                proyectil.dibujar(g);
            }
        }

        dibujarMuerteJefe(g);

        for (Proyectil proyectil : proyectiles) {
            proyectil.dibujar(g);
        }

        for (ProyectilVeneno veneno : venenos) {
            veneno.dibujar(g);
        }

        jugador.dibujar(g);

        dibujarVida(g);
        dibujarEstadoTelarana(g);
        dibujarMunicion(g);
        dibujarMensajeRecompensa(g);
        dibujarEstadoNivel(g);
        dibujarEstadoFinal(g);
    }

    private void dibujarMuerteJefe(Graphics g) {

        if (!animacionMuerteJefe || jefe == null) {
            return;
        }

        Graphics2D g2 = (Graphics2D) g.create();

        long tiempo = System.currentTimeMillis() - inicioMuerteJefe;

        double progreso = Math.min(
                1.0,
                (double) tiempo / DURACION_MUERTE_JEFE
        );

        Rectangle limites = jefe.getLimites();

        int centroX = (int) limites.getCenterX();
        int centroY = (int) limites.getCenterY();

        int oscuridad = (int) (150 * progreso);

        g2.setColor(new Color(0, 0, 0, oscuridad));
        g2.fillRect(0, 0, getWidth(), getHeight());

        int radio = 30 + (int) (progreso * 170);

        int transparencia = Math.max(
                0,
                180 - (int) (progreso * 180)
        );

        g2.setColor(new Color(180, 15, 45, transparencia));

        g2.fillOval(
                centroX - radio,
                centroY - radio,
                radio * 2,
                radio * 2
        );

        g2.setStroke(new BasicStroke(4));

        g2.setColor(new Color(255, 50, 70, transparencia));

        g2.drawOval(
                centroX - radio,
                centroY - radio,
                radio * 2,
                radio * 2
        );

        g2.setStroke(new BasicStroke(3));

        for (int i = 0; i < 12; i++) {

            double angulo = Math.toRadians(i * 30 + tiempo / 8.0);

            int distanciaInicial = 15;
            int distanciaFinal = radio + 20;

            int x1 = centroX + (int) (Math.cos(angulo) * distanciaInicial);
            int y1 = centroY + (int) (Math.sin(angulo) * distanciaInicial);

            int x2 = centroX + (int) (Math.cos(angulo) * distanciaFinal);
            int y2 = centroY + (int) (Math.sin(angulo) * distanciaFinal);

            g2.setColor(new Color(255, 50, 70, transparencia));

            g2.drawLine(x1, y1, x2, y2);
        }

        int tamanoNucleo = Math.max(
                4,
                45 - (int) (progreso * 40)
        );

        g2.setColor(new Color(255, 20, 40));

        g2.fillOval(
                centroX - tamanoNucleo / 2,
                centroY - tamanoNucleo / 2,
                tamanoNucleo,
                tamanoNucleo
        );

        g2.setColor(Color.WHITE);

        g2.fillOval(
                centroX - tamanoNucleo / 4,
                centroY - tamanoNucleo / 4,
                Math.max(2, tamanoNucleo / 2),
                Math.max(2, tamanoNucleo / 2)
        );

        g2.setFont(new Font("Arial", Font.BOLD, 22));
        g2.setColor(new Color(255, 70, 80));

        String mensaje = "¡EL NUCLEO ESTA DESTRUYENDOSE!";

        FontMetrics fm = g2.getFontMetrics();

        int textoX = (getWidth() - fm.stringWidth(mensaje)) / 2;

        g2.drawString(mensaje, textoX, 110);

        g2.dispose();
    }

    private void dibujarPortal(Graphics g) {

        int pulso = (int) (Math.sin(
                System.currentTimeMillis() / 180.0
        ) * 5);

        g.setColor(new Color(90, 20, 150));
        g.fillOval(
                PORTAL_X - 10 - pulso,
                PORTAL_Y - 10 - pulso,
                PORTAL_ANCHO + 20 + pulso * 2,
                PORTAL_ALTO + 20 + pulso * 2
        );

        g.setColor(new Color(170, 65, 255));
        g.fillOval(
                PORTAL_X - 5,
                PORTAL_Y - 5,
                PORTAL_ANCHO + 10,
                PORTAL_ALTO + 10
        );

        g.setColor(new Color(20, 5, 40));
        g.fillOval(
                PORTAL_X,
                PORTAL_Y,
                PORTAL_ANCHO,
                PORTAL_ALTO
        );

        g.setColor(new Color(130, 40, 220));
        g.fillOval(
                PORTAL_X + 12,
                PORTAL_Y + 12,
                PORTAL_ANCHO - 24,
                PORTAL_ALTO - 24
        );

        g.setColor(Color.WHITE);
        g.drawString("PORTAL", PORTAL_X + 9, PORTAL_Y + 80);

        g.setColor(new Color(210, 150, 255));
        g.drawString(
                nivelActual < 3
                        ? "¡AVANZA AL SIGUIENTE NIVEL!"
                        : "¡ENTRA A LA GUARIDA!",
                Math.max(5, PORTAL_X - 55),
                PORTAL_Y + 98
        );
    }

    private void dibujarVidaJefe(Graphics g) {

        if (jefe == null || !jefe.estaViva()) {
            return;
        }

        int ancho = 300;
        int alto = 20;
        int x = (getWidth() - ancho) / 2;
        int y = 45;

        g.setColor(Color.DARK_GRAY);
        g.fillRect(x, y, ancho, alto);

        int vida = jefe.getVida();

        int anchoVida =
                (vida * ancho) / jefe.getVidaMaxima();

        g.setColor(new Color(190, 20, 65));
        g.fillRect(x, y, anchoVida, alto);

        g.setColor(Color.WHITE);
        g.drawRect(x, y, ancho, alto);

        g.drawString(
                "ARAÑA MUTANTE: " + vida + "/" +
                        jefe.getVidaMaxima(),
                x + 70,
                y - 8
        );
    }

    private void dibujarVida(Graphics g) {

        int x = 25;
        int y = 25;
        int ancho = 200;
        int alto = 18;

        g.setColor(Color.DARK_GRAY);
        g.fillRect(x, y, ancho, alto);

        int vida = jugador.getVida();

        int anchoVida =
                (vida * ancho) / jugador.getVidaMaxima();

        if (vida > 50) {
            g.setColor(Color.GREEN);
        } else if (vida > 25) {
            g.setColor(Color.YELLOW);
        } else {
            g.setColor(Color.RED);
        }

        g.fillRect(x, y, anchoVida, alto);

        g.setColor(Color.WHITE);
        g.drawRect(x, y, ancho, alto);

        g.drawString("VIDA: " + vida + "/100", x, y + 35);
    }

    private void dibujarEstadoTelarana(Graphics g) {

        if (jugador.estaInmovilizado()) {

            g.setColor(Color.WHITE);
            g.drawString("¡INMOVILIZADO!", 300, 30);

        } else if (jugador.estaAtrapado()) {

            g.setColor(Color.RED);

            g.drawString(
                    "¡ATRAPADO! Pulsa ESPACIO: " +
                            jugador.getIntentosEscape() + "/10",
                    300,
                    30
            );

        } else if (jugador.estaRalentizado()) {

            g.setColor(Color.CYAN);
            g.drawString("RALENTIZADO", 300, 30);
        }
    }

    private void dibujarMunicion(Graphics g) {

        g.setColor(Color.CYAN);

        g.drawString(
                "PISTOLA ELECTRICA: " +
                        arma.getBalasCargador() + "/12",
                25,
                90
        );

        g.drawString(
                "RESERVA: " + arma.getMunicionReserva(),
                25,
                110
        );

        if (arma.estaRecargando()) {

            g.setColor(Color.YELLOW);
            g.drawString("RECARGANDO...", 25, 130);
        }
    }

    private void dibujarMensajeRecompensa(Graphics g) {

        if (System.currentTimeMillis() - tiempoMensaje < 2500) {

            g.setColor(Color.YELLOW);
            g.drawString(mensajeRecompensa, 25, 155);
        }
    }

    // Muestra en qué nivel se encuentra el jugador.
    private void dibujarEstadoNivel(Graphics g) {

        g.setColor(new Color(210, 150, 255));
        g.setFont(new Font("Arial", Font.BOLD, 16));

        if (zonaFinal) {
            g.drawString("GUARIDA FINAL", getWidth() - 170, 35);
        } else {
            g.drawString(
                    "NIVEL " + nivelActual + " / 3",
                    getWidth() - 130,
                    35
            );
        }
    }

    private void dibujarEstadoFinal(Graphics g) {

        if (jugador.getVida() <= 0) {

            g.setColor(new Color(0, 0, 0, 190));
            g.fillRect(0, 0, getWidth(), getHeight());

            g.setColor(Color.RED);
            g.setFont(new Font("Arial", Font.BOLD, 38));

            String mensaje = "DERROTA";

            FontMetrics fm = g.getFontMetrics();

            g.drawString(
                    mensaje,
                    (getWidth() - fm.stringWidth(mensaje)) / 2,
                    280
            );

            g.setFont(new Font("Arial", Font.PLAIN, 18));
            g.setColor(Color.WHITE);
            g.drawString("Has sido derrotado", 220, 320);
        }

        else if (zonaFinal && victoriaJefe) {

            g.setColor(new Color(0, 0, 0, 190));
            g.fillRect(0, 0, getWidth(), getHeight());

            g.setColor(new Color(190, 90, 255));
            g.setFont(new Font("Arial", Font.BOLD, 38));

            String mensaje = "¡VICTORIA!";

            FontMetrics fm = g.getFontMetrics();

            g.drawString(
                    mensaje,
                    (getWidth() - fm.stringWidth(mensaje)) / 2,
                    280
            );

            g.setFont(new Font("Arial", Font.PLAIN, 18));
            g.setColor(Color.WHITE);
            g.drawString(
                    "Has derrotado a la araña mutante",
                    220,
                    320
            );
        }
    }

    @Override
    public void mouseMoved(MouseEvent e) {

        mouseX = e.getX();
        mouseY = e.getY();

        jugador.apuntar(mouseX, mouseY);
    }

    @Override
    public void mouseDragged(MouseEvent e) {
        mouseMoved(e);
    }

    @Override
    public void mousePressed(MouseEvent e) {

        if (SwingUtilities.isLeftMouseButton(e)) {

            disparando = true;

            if (arma.disparar()) {
                crearProyectil();
            }
        }
    }

    @Override
    public void mouseReleased(MouseEvent e) {
        disparando = false;
    }

    @Override
    public void mouseClicked(MouseEvent e) {}

    @Override
    public void mouseEntered(MouseEvent e) {}

    @Override
    public void mouseExited(MouseEvent e) {}

    private void iniciarAperturaCaja() {

        Caja cajaCercana = null;
        double menorDistancia = 60;

        for (Caja caja : cajas) {

            if (caja.estaAbierta()) {
                continue;
            }

            double centroCajaX =
                    caja.getLimites().getCenterX();

            double centroCajaY =
                    caja.getLimites().getCenterY();

            double distancia = Math.hypot(
                    jugador.getCentroX() - centroCajaX,
                    jugador.getCentroY() - centroCajaY
            );

            if (distancia < menorDistancia) {

                menorDistancia = distancia;
                cajaCercana = caja;
            }
        }

        if (cajaCercana != null) {

            cajaEnApertura = cajaCercana;
            cajaEnApertura.iniciarApertura();
        }
    }

    private void actualizarAperturaCaja() {

        if (cajaEnApertura == null) {
            return;
        }

        double distancia = Math.hypot(
                jugador.getCentroX() -
                        cajaEnApertura.getLimites().getCenterX(),

                jugador.getCentroY() -
                        cajaEnApertura.getLimites().getCenterY()
        );

        if (!teclaEPresionada || distancia > 60) {

            cajaEnApertura.cancelarApertura();
            cajaEnApertura = null;

            return;
        }

        if (cajaEnApertura.actualizarApertura()) {

            entregarRecompensa(cajaEnApertura);
            cajaEnApertura = null;
        }
    }

    private void entregarRecompensa(Caja caja) {

        Random random = new Random();
        int premio = random.nextInt(2);

        if (caja.esEspecial()) {

            if (premio == 0) {

                arma.agregarMunicion(30);
                mensajeRecompensa = "¡COFRE! +30 BALAS";

            } else {

                jugador.curar(50);
                mensajeRecompensa = "¡COFRE! +50 VIDA";
            }

        } else {

            if (premio == 0) {

                arma.agregarMunicion(15);
                mensajeRecompensa = "CAJA: +15 BALAS";

            } else {

                jugador.curar(25);
                mensajeRecompensa = "CAJA: +25 VIDA";
            }
        }

        tiempoMensaje = System.currentTimeMillis();
    }
}
