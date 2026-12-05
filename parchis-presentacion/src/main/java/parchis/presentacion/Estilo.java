package parchis.presentacion;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;

/** Colores, letras y botones de los storyboards de Figma. */
final class Estilo {

    static final Color FONDO = new Color(0xF4F4F4);
    static final Color PANEL = Color.WHITE;
    static final Color BOTON = new Color(0x2B2B2B);
    static final Color TEXTO = new Color(0x1E1E1E);
    static final Color TEXTO_SUAVE = new Color(0x5A5A5A);
    static final Color AZUL = new Color(0x4F5BE8);
    static final Color AMARILLO = new Color(0xF2E63C);
    static final Color ROJO = new Color(0xEE4B4B);
    static final Color VERDE = new Color(0x1DA81D);
    static final Color MARCO = new Color(0x9B2A14);

    static final Font TITULO = new Font("SansSerif", Font.PLAIN, 18);
    static final Font NORMAL = new Font("SansSerif", Font.PLAIN, 15);
    static final Font GRANDE = new Font("SansSerif", Font.BOLD, 20);

    private Estilo() {
    }

    static Color color(String nombre) {
        if ("Azul".equals(nombre)) {
            return AZUL;
        }
        if ("Amarillo".equals(nombre)) {
            return AMARILLO;
        }
        if ("Rojo".equals(nombre)) {
            return ROJO;
        }
        if ("Verde".equals(nombre)) {
            return VERDE;
        }
        return Color.LIGHT_GRAY;
    }

    static JButton boton(String texto) {
        JButton b = new JButton(texto);
        b.setFont(NORMAL);
        b.setForeground(Color.WHITE);
        b.setBackground(BOTON);
        b.setOpaque(true);
        b.setContentAreaFilled(true);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16));
        return b;
    }

    static JButton botonGrande(String texto) {
        JButton b = boton(texto);
        b.setPreferredSize(new Dimension(150, 110));
        return b;
    }

    static JLabel etiqueta(String texto, Font fuente) {
        JLabel l = new JLabel(texto, SwingConstants.CENTER);
        l.setFont(fuente);
        l.setForeground(TEXTO);
        return l;
    }

    static JTextField campo() {
        JTextField t = new JTextField(14);
        t.setFont(NORMAL);
        t.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0xD9D9D9), 1, true),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)));
        return t;
    }
}
