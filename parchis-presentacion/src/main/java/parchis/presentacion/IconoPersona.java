package parchis.presentacion;

import javax.swing.Icon;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

/** Silueta de persona de la sala del storyboard, con un circulo del color del jugador. */
class IconoPersona implements Icon {

    private final Color color;

    IconoPersona(Color color) {
        this.color = color;
    }

    @Override
    public void paintIcon(Component c, Graphics g0, int x, int y) {
        Graphics2D g = (Graphics2D) g0.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setStroke(new BasicStroke(2.5f));
        g.setColor(Estilo.TEXTO);
        g.drawOval(x + 10, y + 2, 12, 12);
        g.drawArc(x + 4, y + 18, 24, 22, 0, 180);
        g.drawLine(x + 4, y + 29, x + 4, y + 34);
        g.drawLine(x + 28, y + 29, x + 28, y + 34);
        g.setColor(color);
        g.fillOval(x + 24, y + 22, 11, 11);
        g.setColor(Estilo.TEXTO);
        g.setStroke(new BasicStroke(1f));
        g.drawOval(x + 24, y + 22, 11, 11);
        g.dispose();
    }

    @Override
    public int getIconWidth() {
        return 38;
    }

    @Override
    public int getIconHeight() {
        return 36;
    }
}
