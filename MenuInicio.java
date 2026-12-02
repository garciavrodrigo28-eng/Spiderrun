
package spiderrun.interfaz;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class MenuInicio extends JPanel {

    private Image imagenFondo;

    public MenuInicio(Runnable jugar, Runnable verTop, Runnable salir) {

        // Carga la imagen desde la carpeta principal del proyecto.
        imagenFondo = new ImageIcon("fondo_menu.png").getImage();

        setLayout(new GridBagLayout());

        JPanel contenido = new JPanel();
        contenido.setLayout(new BoxLayout(contenido, BoxLayout.Y_AXIS));
        contenido.setOpaque(false);

        JLabel titulo = new JLabel("SPIDER RUN");
        titulo.setFont(new Font("Serif", Font.BOLD, 48));
        titulo.setForeground(new Color(200, 35, 45));
        titulo.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitulo = new JLabel("SOBREVIVE A LA GUARIDA");
        subtitulo.setFont(new Font("Arial", Font.BOLD, 13));
        subtitulo.setForeground(Color.WHITE);
        subtitulo.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel advertencia = new JLabel("EL PELIGRO ACECHA EN LA OSCURIDAD...");
        advertencia.setFont(new Font("Arial", Font.ITALIC, 10));
        advertencia.setForeground(new Color(200, 170, 170));
        advertencia.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton botonJugar = crearBoton("JUGAR");
        JButton botonTop = crearBoton("TOP 10");
        JButton botonSalir = crearBoton("SALIR");

        botonJugar.addActionListener(e -> jugar.run());
        botonTop.addActionListener(e -> verTop.run());
        botonSalir.addActionListener(e -> salir.run());

        contenido.add(Box.createVerticalStrut(20));
        contenido.add(titulo);
        contenido.add(Box.createVerticalStrut(12));
        contenido.add(subtitulo);
        contenido.add(Box.createVerticalStrut(8));
        contenido.add(advertencia);
        contenido.add(Box.createVerticalStrut(45));
        contenido.add(botonJugar);
        contenido.add(Box.createVerticalStrut(18));
        contenido.add(botonTop);
        contenido.add(Box.createVerticalStrut(18));
        contenido.add(botonSalir);

        add(contenido);
    }

    private JButton crearBoton(String texto) {

        JButton boton = new JButton(texto);

        boton.setFont(new Font("Arial", Font.BOLD, 19));
        boton.setForeground(Color.WHITE);
        boton.setBackground(new Color(45, 15, 20));
        boton.setPreferredSize(new Dimension(230, 50));
        boton.setMaximumSize(new Dimension(230, 50));
        boton.setAlignmentX(Component.CENTER_ALIGNMENT);
        boton.setFocusPainted(false);
        boton.setBorder(BorderFactory.createLineBorder(
                new Color(160, 30, 40), 2
        ));
        boton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        boton.setOpaque(true);

        boton.addMouseListener(new MouseAdapter() {

            public void mouseEntered(MouseEvent e) {
                boton.setBackground(new Color(110, 20, 30));
            }

            public void mouseExited(MouseEvent e) {
                boton.setBackground(new Color(45, 15, 20));
            }
        });

        return boton;
    }

    @Override
    protected void paintComponent(Graphics g) {

        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g.create();

        // Dibuja la imagen ocupando todo el menú.
        if (imagenFondo != null && imagenFondo.getWidth(this) > 0) {
            g2.setRenderingHint(
                    RenderingHints.KEY_INTERPOLATION,
                    RenderingHints.VALUE_INTERPOLATION_BILINEAR
            );

            g2.drawImage(imagenFondo, 0, 0,
                    getWidth(), getHeight(), this);
        } else {
            g2.setColor(Color.BLACK);
            g2.fillRect(0, 0, getWidth(), getHeight());
        }

        // Oscurece ligeramente el centro para que se lean los botones.
        g2.setColor(new Color(0, 0, 0, 115));
        g2.fillRoundRect(
                getWidth() / 2 - 175,
                35,
                350,
                getHeight() - 70,
                25,
                25
        );

        g2.dispose();
    }
}
