
package spiderrun.interfaz;

import spiderrun.datos.TablaPuntuaciones;

import javax.swing.*;
import java.awt.*;

public class Ventana extends JFrame {

    private CardLayout tarjetas;
    private JPanel contenedor;
    private String nombreJugador;

    public Ventana() {

        setTitle("Spider Run");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        tarjetas = new CardLayout();
        contenedor = new JPanel(tarjetas);

        MenuInicio menu = new MenuInicio(
                this::iniciarPartida,
                this::mostrarTop,
                this::salir
        );

        contenedor.add(menu, "MENU");

        add(contenedor);

        tarjetas.show(contenedor, "MENU");

        setSize(600, 600);
        setLocationRelativeTo(null);

        setVisible(true);
    }

    private void iniciarPartida() {

        nombreJugador = JOptionPane.showInputDialog(
                this,
                "Ingresa tu nombre:",
                "NUEVA PARTIDA",
                JOptionPane.PLAIN_MESSAGE
        );

        if (nombreJugador == null || nombreJugador.trim().isEmpty()) {
            return;
        }

        nombreJugador = nombreJugador.trim();

        PanelJuego panel = new PanelJuego(nombreJugador);

        contenedor.add(panel, "JUEGO");

        tarjetas.show(contenedor, "JUEGO");

        // Ajusta la ventana al tamaño necesario para mostrar el mapa completo.
        pack();

        setLocationRelativeTo(null);

        panel.requestFocusInWindow();
    }

    private void mostrarTop() {

        TablaPuntuaciones tabla = new TablaPuntuaciones();
        tabla.setVisible(true);
    }

    private void salir() {

        System.exit(0);
    }

    public String getNombreJugador() {

        return nombreJugador;
    }
}
