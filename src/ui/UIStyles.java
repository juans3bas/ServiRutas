package ui;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class UIStyles {
    // Paleta Corporativa ServiRutas Colombia S.A.S.
    public static final Color AZUL_NAVAL = new Color(15, 35, 68);          // #0F2344
    public static final Color AZUL_CORPORATIVO = new Color(28, 78, 148);   // #1C4E94
    public static final Color AMBAR_LOGISTICO = new Color(230, 138, 0);    // #E68A00
    public static final Color AMBAR_OSCURO = new Color(196, 114, 0);
    public static final Color COLOR_BLANCO = Color.WHITE;
    public static final Color GRIS_CLARO = new Color(243, 246, 250);       // #F3F6FA
    public static final Color GRIS_BORDE = new Color(214, 222, 232);
    public static final Color COLOR_TEXTO = new Color(28, 36, 48);
    public static final Color COLOR_TEXTO_SUAVE = new Color(95, 108, 123);

    // Semántica de estados
    public static final Color COLOR_EXITO = new Color(26, 135, 84);
    public static final Color COLOR_ALERTA = new Color(217, 119, 6);
    public static final Color COLOR_PELIGRO = new Color(198, 40, 40);

    // Alias de compatibilidad
    public static final Color COLOR_PRIMARIO = AZUL_NAVAL;
    public static final Color COLOR_SECUNDARIO = AZUL_CORPORATIVO;
    public static final Color COLOR_FONDO = GRIS_CLARO;

    // Tipografía
    public static final Font FUENTE_TITULO = new Font("Segoe UI", Font.BOLD, 20);
    public static final Font FUENTE_SUBTITULO = new Font("Segoe UI", Font.BOLD, 14);
    public static final Font FUENTE_KPI = new Font("Segoe UI", Font.BOLD, 24);
    public static final Font FUENTE_NORMAL = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FUENTE_BOTON = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font FUENTE_MONO = new Font("Consolas", Font.PLAIN, 12);

    public static JButton crearBotonPrimario(String texto) {
        return crearBotonEstilizado(texto, AZUL_CORPORATIVO, AZUL_NAVAL, COLOR_BLANCO);
    }

    public static JButton crearBotonAmbar(String texto) {
        return crearBotonEstilizado(texto, AMBAR_LOGISTICO, AMBAR_OSCURO, COLOR_BLANCO);
    }

    public static JButton crearBotonExito(String texto) {
        return crearBotonEstilizado(texto, COLOR_EXITO, new Color(19, 105, 65), COLOR_BLANCO);
    }

    public static JButton crearBotonPeligro(String texto) {
        return crearBotonEstilizado(texto, COLOR_PELIGRO, new Color(155, 28, 28), COLOR_BLANCO);
    }

    public static JButton crearBotonSecundario(String texto) {
        return crearBotonEstilizado(texto, new Color(226, 232, 240), new Color(203, 213, 225), COLOR_TEXTO);
    }

    public static JButton crearBotonMenuLateral(String texto) {
        JButton btn = new JButton(texto);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setBackground(AZUL_NAVAL);
        btn.setForeground(COLOR_BLANCO);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setOpaque(true);
        btn.setBorder(new EmptyBorder(12, 18, 12, 18));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        btn.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) {
                if (btn.getBackground().equals(AZUL_NAVAL)) {
                    btn.setBackground(AZUL_CORPORATIVO);
                }
            }
            @Override public void mouseExited(MouseEvent e) {
                if (btn.getBackground().equals(AZUL_CORPORATIVO)) {
                    btn.setBackground(AZUL_NAVAL);
                }
            }
        });
        return btn;
    }

    private static JButton crearBotonEstilizado(String texto, Color base, Color hover, Color fg) {
        JButton btn = new JButton(texto);
        btn.setBackground(base);
        btn.setForeground(fg);
        btn.setFont(FUENTE_BOTON);
        btn.setFocusPainted(false);
        btn.setOpaque(true);
        btn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(base.darker(), 1),
                new EmptyBorder(8, 16, 8, 16)
        ));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) {
                if (btn.isEnabled()) btn.setBackground(hover);
            }
            @Override public void mouseExited(MouseEvent e) {
                if (btn.isEnabled()) btn.setBackground(base);
            }
        });
        return btn;
    }

    public static Border crearBordeTarjeta(String titulo) {
        return BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder(
                        BorderFactory.createLineBorder(GRIS_BORDE, 1),
                        " " + titulo + " ",
                        0, 0, FUENTE_SUBTITULO, AZUL_NAVAL
                ),
                new EmptyBorder(12, 14, 12, 14)
        );
    }

    public static void estilarTabla(JTable tabla, int columnaEstado) {
        tabla.setRowHeight(30);
        tabla.setFont(FUENTE_NORMAL);
        tabla.setGridColor(GRIS_BORDE);
        tabla.setSelectionBackground(new Color(219, 234, 254));
        tabla.setSelectionForeground(AZUL_NAVAL);
        tabla.setAutoCreateRowSorter(true);

        JTableHeader header = tabla.getTableHeader();
        header.setBackground(AZUL_NAVAL);
        header.setForeground(COLOR_BLANCO);
        header.setFont(new Font("Segoe UI", Font.BOLD, 13));
        header.setPreferredSize(new Dimension(header.getPreferredSize().width, 34));

        if (columnaEstado >= 0 && columnaEstado < tabla.getColumnModel().getColumnCount()) {
            tabla.getColumnModel().getColumn(columnaEstado).setCellRenderer(new DefaultTableCellRenderer() {
                @Override
                public Component getTableCellRendererComponent(JTable table, Object value,
                                                               boolean isSelected, boolean hasFocus,
                                                               int row, int column) {
                    JLabel lbl = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                    lbl.setHorizontalAlignment(SwingConstants.CENTER);
                    lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
                    String st = value != null ? value.toString() : "";
                    if (!isSelected) {
                        if (st.contains("ENTREGADO")) {
                            lbl.setBackground(new Color(220, 252, 231));
                            lbl.setForeground(new Color(22, 101, 52));
                        } else if (st.contains("AGOTADOS")) {
                            lbl.setBackground(new Color(254, 226, 226));
                            lbl.setForeground(new Color(153, 27, 27));
                        } else if (st.contains("NOVEDAD") || st.contains("BODEGA") || st.contains("REENVIO")) {
                            lbl.setBackground(new Color(254, 243, 199));
                            lbl.setForeground(new Color(146, 64, 14));
                        } else if (st.contains("EN_CAMINO") || st.contains("ASIGNADO")) {
                            lbl.setBackground(new Color(219, 234, 254));
                            lbl.setForeground(new Color(30, 64, 175));
                        } else {
                            lbl.setBackground(COLOR_BLANCO);
                            lbl.setForeground(COLOR_TEXTO);
                        }
                    }
                    return lbl;
                }
            });
        }
    }
}
