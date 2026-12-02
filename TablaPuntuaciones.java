
package spiderrun.datos;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;

public class TablaPuntuaciones extends JFrame {

    private JTable tabla;
    private DefaultTableModel modelo;

    public TablaPuntuaciones() {

        setTitle("SPIDER RUN - TOP 10");
        setSize(450, 400);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setResizable(false);

        getContentPane().setBackground(new Color(12, 8, 12));

        modelo = new DefaultTableModel(
                new Object[]{"POSICION", "JUGADOR", "PUNTOS"}, 0) {

            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };

        tabla = new JTable(modelo);
        tabla.setFont(new Font("Arial", Font.BOLD, 15));
        tabla.setRowHeight(34);
        tabla.setBackground(new Color(25, 18, 22));
        tabla.setForeground(Color.WHITE);
        tabla.setGridColor(new Color(85, 35, 40));
        tabla.setSelectionBackground(new Color(110, 25, 35));
        tabla.setSelectionForeground(Color.WHITE);
        tabla.setShowVerticalLines(false);

        // Personaliza el encabezado de la tabla.
        tabla.getTableHeader().setFont(new Font("Arial", Font.BOLD, 14));
        tabla.getTableHeader().setBackground(new Color(65, 15, 22));
        tabla.getTableHeader().setForeground(Color.WHITE);
        tabla.getTableHeader().setPreferredSize(new Dimension(0, 35));
        tabla.getTableHeader().setReorderingAllowed(false);

        // Resalta los tres primeros puestos.
        tabla.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {

            @Override
            public Component getTableCellRendererComponent(
                    JTable tabla, Object valor, boolean seleccionado,
                    boolean tieneFoco, int fila, int columna) {

                JLabel celda = (JLabel) super.getTableCellRendererComponent(
                        tabla, valor, seleccionado, tieneFoco, fila, columna
                );

                celda.setHorizontalAlignment(SwingConstants.CENTER);
                celda.setBorder(BorderFactory.createEmptyBorder(0, 5, 0, 5));

                if (!seleccionado) {

                    if (fila == 0) {
                        celda.setBackground(new Color(100, 35, 30));
                    } else if (fila == 1) {
                        celda.setBackground(new Color(65, 65, 70));
                    } else if (fila == 2) {
                        celda.setBackground(new Color(75, 45, 30));
                    } else {
                        celda.setBackground(new Color(25, 18, 22));
                    }

                    celda.setForeground(Color.WHITE);
                }

                return celda;
            }
        });

        JScrollPane scroll = new JScrollPane(tabla);
        scroll.getViewport().setBackground(new Color(12, 8, 12));
        scroll.setBorder(BorderFactory.createLineBorder(
                new Color(110, 30, 40), 2
        ));

        JLabel titulo = new JLabel(
                "MEJORES JUGADORES", SwingConstants.CENTER
        );

        titulo.setFont(new Font("Serif", Font.BOLD, 25));
        titulo.setForeground(new Color(200, 40, 50));
        titulo.setBackground(new Color(12, 8, 12));
        titulo.setOpaque(true);
        titulo.setPreferredSize(new Dimension(450, 70));

        getContentPane().setLayout(new BorderLayout());
        getContentPane().add(titulo, BorderLayout.NORTH);
        getContentPane().add(scroll, BorderLayout.CENTER);

        cargarPuntuaciones();
    }

    private void cargarPuntuaciones() {

        modelo.setRowCount(0);

        GestorPuntuaciones gestor = new GestorPuntuaciones();
        ArrayList<Puntuacion> puntuaciones =
                gestor.obtenerMejoresPuntuaciones();

        int posicion = 1;

        for (Puntuacion puntuacion : puntuaciones) {

            modelo.addRow(new Object[]{
                    posicion,
                    puntuacion.getNombre(),
                    puntuacion.getPuntos()
            });

            posicion++;
        }
    }
}
