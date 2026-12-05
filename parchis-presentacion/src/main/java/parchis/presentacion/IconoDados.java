package parchis.presentacion;

import javax.swing.Icon;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

/** Dibuja uno o dos dados con sus puntos. */
class IconoDados implements Icon {

    private final int dado1;
    private final int dado2;
    private final int lado;

    IconoDados(int dado1, int dado2, int lado) {
        this.dado1 = dado1;
        this.dado2 = dado2;
        this.lado = lado;
    }

    @Override
    public void paintIcon(Component c, Graphics g0, int x, int y) {
        Graphics2D g = (Graphics2D) g0.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        dibujar(g, x, y, dado1);
        dibujar(g, x + lado + lado / 4, y, dado2);
        g.dispose();
    }

    private void dibujar(Graphics2D g, int x, int y, int valor) {
        g.setColor(Color.WHITE);
        g.fillRoundRect(x, y, lado, lado, lado / 4, lado / 4);
        g.setColor(Estilo.TEXTO);
        g.setStroke(new BasicStroke(Math.max(2f, lado / 20f)));
        g.drawRoundRect(x, y, lado, lado, lado / 4, lado / 4);
        int p = lado / 7;
        int a = x + lado / 4;
        int b = x + lado / 2;
        int cc = x + 3 * lado / 4;
        int f1 = y + lado / 4;
        int f2 = y + lado / 2;
        int f3 = y + 3 * lado / 4;
        int[][] puntos;
        switch (valor) {
            case 1: puntos = new int[][]{{b, f2}}; break;
            case 2: puntos = new int[][]{{a, f1}, {cc, f3}}; break;
            case 3: puntos = new int[][]{{a, f1}, {b, f2}, {cc, f3}}; break;
            case 4: puntos = new int[][]{{a, f1}, {cc, f1}, {a, f3}, {cc, f3}}; break;
            case 5: puntos = new int[][]{{a, f1}, {cc, f1}, {b, f2}, {a, f3}, {cc, f3}}; break;
            case 6: puntos = new int[][]{{a, f1}, {cc, f1}, {a, f2}, {cc, f2}, {a, f3}, {cc, f3}}; break;
            default: puntos = new int[0][];
        }
        for (int[] q : puntos) {
            g.fillOval(q[0] - p / 2, q[1] - p / 2, p, p);
        }
    }

    @Override
    public int getIconWidth() {
        return 2 * lado + lado / 4 + 2;
    }

    @Override
    public int getIconHeight() {
        return lado + 2;
    }
}
