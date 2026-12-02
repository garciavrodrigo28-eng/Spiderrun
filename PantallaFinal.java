
package spiderrun.interfaz;

import spiderrun.datos.GestorPuntuaciones;
import spiderrun.datos.TablaPuntuaciones;

import javax.swing.*;
import java.awt.*;

public class PantallaFinal {

    public static void mostrar(Component padre, String nombre,
                               int puntos, boolean victoria) {

        String resultado = victoria
                ? "HAS SOBREVIVIDO"
                : "HAS SIDO ELIMINADO";

        // Guarda el resultado de la partida.
        GestorPuntuaciones gestor = new GestorPuntuaciones();
        gestor.guardarPuntuacion(nombre, puntos);

        JDialog dialogo = new JDialog(
                SwingUtilities.getWindowAncestor(padre),
                "SPIDER RUN - RESULTADO",
                Dialog.ModalityType.APPLICATION_MODAL
        );

        dialogo.setSize(450, 400);
        dialogo.setLocationRelativeTo(padre);
        dialogo.setResizable(false);
        dialogo.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);

        JPanel fondo = new JPanel(new BorderLayout()) {

            @Override
            protected void paintComponent(Graphics g) {

                super.paintComponent(g);

                Graphics2D g2 = (Graphics2D) g.create();

                GradientPaint degradado = new GradientPaint(
                        0, 0, new Color(5, 5, 8),
                        getWidth(), getHeight(), new Color(45, 8, 15)
                );

                g2.setPaint(degradado);
                g2.fillRect(0, 0, getWidth(), getHeight());

                // Dibuja telarañas decorativas.
                g2.setColor(new Color(130, 130, 130, 60));

                for (int i = 0; i < 8; i++) {
                    g2.drawLine(0, 0, i * 25, 100);
                    g2.drawLine(getWidth(), 0,
                            getWidth() - i * 25, 100);
                }

                g2.dispose();
            }
        };

        JPanel contenido = new JPanel();
        contenido.setOpaque(false);
        contenido.setLayout(new BoxLayout(contenido, BoxLayout.Y_AXIS));
        contenido.setBorder(BorderFactory.createEmptyBorder(
                35, 25, 25, 25
        ));

        JLabel titulo = new JLabel(resultado);
        titulo.setFont(new Font("Serif", Font.BOLD, 29));
        titulo.setForeground(victoria
                ? new Color(180, 40, 50)
                : new Color(220, 25, 35));
        titulo.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitulo = new JLabel("SPIDER RUN");
        subtitulo.setFont(new Font("Arial", Font.BOLD, 15));
        subtitulo.setForeground(Color.LIGHT_GRAY);
        subtitulo.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel jugador = new JLabel("JUGADOR: " + nombre);
        jugador.setFont(new Font("Arial", Font.BOLD, 17));
        jugador.setForeground(Color.WHITE);
        jugador.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel puntuacion = new JLabel("PUNTUACIÓN: " + puntos);
        puntuacion.setFont(new Font("Arial", Font.BOLD, 21));
        puntuacion.setForeground(new Color(200, 45, 50));
        puntuacion.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton botonTop = crearBoton("VER TOP 10");
        JButton botonCerrar = crearBoton("CERRAR");

        botonTop.addActionListener(e -> {
            dialogo.dispose();

            TablaPuntuaciones tabla = new TablaPuntuaciones();
            tabla.setVisible(true);
        });

        botonCerrar.addActionListener(e -> dialogo.dispose());

        contenido.add(titulo);
        contenido.add(Box.createVerticalStrut(10));
        contenido.add(subtitulo);
        contenido.add(Box.createVerticalStrut(35));
        contenido.add(jugador);
        contenido.add(Box.createVerticalStrut(15));
        contenido.add(puntuacion);
        contenido.add(Box.createVerticalStrut(35));
        contenido.add(botonTop);
        contenido.add(Box.createVerticalStrut(15));
        contenido.add(botonCerrar);

        fondo.add(contenido, BorderLayout.CENTER);

        dialogo.add(fondo);
        dialogo.setVisible(true);
    }

    private static JButton crearBoton(String texto) {

        JButton boton = new JButton(texto);

        boton.setFont(new Font("Arial", Font.BOLD, 15));
        boton.setForeground(Color.WHITE);
        boton.setBackground(new Color(55, 15, 22));
        boton.setPreferredSize(new Dimension(200, 42));
        boton.setMaximumSize(new Dimension(200, 42));
        boton.setAlignmentX(Component.CENTER_ALIGNMENT);
        boton.setFocusPainted(false);
        boton.setBorder(BorderFactory.createLineBorder(
                new Color(140, 30, 40), 2
        ));
        boton.setCursor(new Cursor(Cursor.HAND_CURSOR));

        return boton;
    }
}
