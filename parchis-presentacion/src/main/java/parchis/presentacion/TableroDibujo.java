package parchis.presentacion;

import parchis.dtos.EstadoFicha;
import parchis.dtos.EstadoJuegoDTO;
import parchis.dtos.FichaDTO;
import parchis.dtos.JugadorPartidaDTO;

import javax.swing.JPanel;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Ellipse2D;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Dibuja el tablero del storyboard: casas azul (arriba a la izquierda), amarilla (arriba a la derecha),
 * roja (abajo a la izquierda) y verde (abajo a la derecha), 68 casillas y un pasillo por color.
 * Al hacer clic en una ficha marcada avisa a quien escucha (CU-03).
 */
class TableroDibujo extends JPanel {

    private static final long serialVersionUID = 1L;
    private static final int N = 19;
    private static final Set<Integer> SEGUROS = new HashSet<Integer>(
            Arrays.asList(5, 12, 17, 22, 29, 34, 39, 46, 51, 56, 63, 68));
    private static final Map<Integer, String> SALIDAS = new HashMap<Integer, String>();

    static {
        SALIDAS.put(5, "Amarillo");
        SALIDAS.put(22, "Azul");
        SALIDAS.put(39, "Rojo");
        SALIDAS.put(56, "Verde");
    }

    /** Recibe el numero de ficha (0 a 3) cuando el jugador hace clic en una ficha marcada. */
    interface AlElegirFicha {
        void elegida(int numero);
    }

    private EstadoJuegoDTO estado;
    private AlElegirFicha escucha;
    private final List<Object[]> zonas = new ArrayList<Object[]>();

    TableroDibujo() {
        setPreferredSize(new Dimension(640, 640));
        setBackground(Estilo.FONDO);
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                for (Object[] z : zonas) {
                    if (((Ellipse2D) z[0]).contains(e.getPoint()) && escucha != null) {
                        escucha.elegida((Integer) z[1]);
                        return;
                    }
                }
            }
        });
    }

    void setEscucha(AlElegirFicha escucha) {
        this.escucha = escucha;
    }

    void mostrar(EstadoJuegoDTO estado) {
        this.estado = estado;
        repaint();
    }

    // ------------------------------------------------------------ geometria (fila, columna)

    /** Fila y columna de la casilla 1 a 68 del anillo. */
    static int[] casilla(int k) {
        if (k <= 8) {
            return new int[]{8, 19 - k};
        }
        if (k <= 16) {
            return new int[]{16 - k, 10};
        }
        if (k == 17) {
            return new int[]{0, 9};
        }
        if (k <= 25) {
            return new int[]{k - 18, 8};
        }
        if (k <= 33) {
            return new int[]{8, 33 - k};
        }
        if (k == 34) {
            return new int[]{9, 0};
        }
        if (k <= 42) {
            return new int[]{10, k - 35};
        }
        if (k <= 50) {
            return new int[]{k - 32, 8};
        }
        if (k == 51) {
            return new int[]{18, 9};
        }
        if (k <= 59) {
            return new int[]{70 - k, 10};
        }
        if (k <= 67) {
            return new int[]{10, k - 49};
        }
        return new int[]{9, 18};
    }

    /** Fila y columna de la casilla 1 a 7 del pasillo de un color. */
    static int[] pasillo(String color, int p) {
        if ("Amarillo".equals(color)) {
            return new int[]{9, 18 - p};
        }
        if ("Azul".equals(color)) {
            return new int[]{p, 9};
        }
        if ("Rojo".equals(color)) {
            return new int[]{9, p};
        }
        return new int[]{18 - p, 9};
    }

    // ------------------------------------------------------------ dibujo

    @Override
    protected void paintComponent(Graphics g0) {
        super.paintComponent(g0);
        Graphics2D g = (Graphics2D) g0.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int lado = Math.min(getWidth(), getHeight()) - 20;
        int c = lado / N;
        int x0 = (getWidth() - c * N) / 2;
        int y0 = (getHeight() - c * N) / 2;
        g.setColor(Estilo.MARCO);
        g.fillRect(x0 - 8, y0 - 8, c * N + 16, c * N + 16);
        g.setColor(Color.WHITE);
        g.fillRect(x0, y0, c * N, c * N);

        dibujarCasa(g, x0, y0, c, 0, 0, Estilo.AZUL);
        dibujarCasa(g, x0, y0, c, 0, 11, Estilo.AMARILLO);
        dibujarCasa(g, x0, y0, c, 11, 0, Estilo.ROJO);
        dibujarCasa(g, x0, y0, c, 11, 11, Estilo.VERDE);

        g.setFont(new Font("SansSerif", Font.PLAIN, Math.max(7, c / 3)));
        for (int k = 1; k <= 68; k++) {
            int[] rc = casilla(k);
            Color fondo = Color.WHITE;
            if (SALIDAS.containsKey(k)) {
                fondo = aclarar(Estilo.color(SALIDAS.get(k)));
            } else if (SEGUROS.contains(k)) {
                fondo = new Color(0xE6E6E6);
            }
            celda(g, x0, y0, c, rc, fondo);
            if (SEGUROS.contains(k)) {
                g.setColor(Color.GRAY);
                g.drawOval(x0 + rc[1] * c + c / 4, y0 + rc[0] * c + c / 4, c / 2, c / 2);
            }
            g.setColor(Color.DARK_GRAY);
            g.drawString(String.valueOf(k), x0 + rc[1] * c + 2, y0 + rc[0] * c + c / 3 + 1);
        }
        for (String color : new String[]{"Azul", "Amarillo", "Rojo", "Verde"}) {
            for (int p = 1; p <= 7; p++) {
                celda(g, x0, y0, c, pasillo(color, p), Estilo.color(color));
            }
        }
        dibujarCentro(g, x0, y0, c);
        dibujarFichas(g, x0, y0, c);
        g.dispose();
    }

    private void dibujarCasa(Graphics2D g, int x0, int y0, int c, int fila, int col, Color color) {
        int x = x0 + col * c;
        int y = y0 + fila * c;
        g.setColor(Color.WHITE);
        g.fillRect(x, y, 8 * c, 8 * c);
        g.setColor(color);
        g.fillOval(x + c / 2, y + c / 2, 7 * c, 7 * c);
        g.setColor(Color.WHITE);
        g.fillOval(x + 2 * c, y + 2 * c, 4 * c, 4 * c);
        g.setColor(Color.DARK_GRAY);
        g.drawOval(x + c / 2, y + c / 2, 7 * c, 7 * c);
    }

    private void dibujarCentro(Graphics2D g, int x0, int y0, int c) {
        int ax = x0 + 8 * c;
        int ay = y0 + 8 * c;
        int bx = x0 + 11 * c;
        int by = y0 + 11 * c;
        int mx = (ax + bx) / 2;
        int my = (ay + by) / 2;
        triangulo(g, Estilo.AZUL, ax, ay, bx, ay, mx, my);
        triangulo(g, Estilo.AMARILLO, bx, ay, bx, by, mx, my);
        triangulo(g, Estilo.VERDE, ax, by, bx, by, mx, my);
        triangulo(g, Estilo.ROJO, ax, ay, ax, by, mx, my);
    }

    private void triangulo(Graphics2D g, Color color, int x1, int y1, int x2, int y2, int x3, int y3) {
        Polygon p = new Polygon(new int[]{x1, x2, x3}, new int[]{y1, y2, y3}, 3);
        g.setColor(color);
        g.fillPolygon(p);
        g.setColor(Color.DARK_GRAY);
        g.drawPolygon(p);
    }

    private void celda(Graphics2D g, int x0, int y0, int c, int[] rc, Color fondo) {
        g.setColor(fondo);
        g.fillRect(x0 + rc[1] * c, y0 + rc[0] * c, c, c);
        g.setColor(Color.GRAY);
        g.drawRect(x0 + rc[1] * c, y0 + rc[0] * c, c, c);
    }

    private void dibujarFichas(Graphics2D g, int x0, int y0, int c) {
        zonas.clear();
        if (estado == null) {
            return;
        }
        Map<String, Integer> enLugar = new HashMap<String, Integer>();
        boolean miTurno = estado.getJugadorLocal() != null
                && estado.getJugadorLocal().getNombre().equals(estado.getJugadorEnTurno());
        for (JugadorPartidaDTO j : estado.getJugadores()) {
            if (j.isAbandono()) {
                continue;
            }
            int enMeta = 0;
            for (FichaDTO f : j.getFichas()) {
                double[] centro;
                if (f.getEstado() == EstadoFicha.CASA) {
                    centro = enCasa(j.getColor(), f.getNumero(), x0, y0, c);
                } else if (f.getEstado() == EstadoFicha.META) {
                    centro = enMeta(j.getColor(), enMeta++, x0, y0, c);
                } else {
                    int[] rc = f.getEstado() == EstadoFicha.ANILLO ? casilla(f.getCasilla())
                            : pasillo(j.getColor(), f.getCasilla());
                    String clave = rc[0] + "," + rc[1];
                    int orden = enLugar.containsKey(clave) ? enLugar.get(clave) : 0;
                    enLugar.put(clave, orden + 1);
                    centro = new double[]{x0 + rc[1] * c + c / 2.0 + (orden == 0 ? 0 : c * 0.28),
                            y0 + rc[0] * c + c / 2.0 + (orden == 0 ? 0 : c * 0.28)};
                }
                boolean movible = j.isLocal() && miTurno && estado.getFichasMovibles().contains(f.getNumero());
                ficha(g, centro, c * 0.42, Estilo.color(j.getColor()), f.getNumero(), movible);
                if (movible) {
                    double r = c * 0.42;
                    zonas.add(new Object[]{new Ellipse2D.Double(centro[0] - r, centro[1] - r, 2 * r, 2 * r),
                            f.getNumero()});
                }
            }
        }
    }

    private double[] enCasa(String color, int numero, int x0, int y0, int c) {
        int fila = "Azul".equals(color) || "Amarillo".equals(color) ? 0 : 11;
        int col = "Azul".equals(color) || "Rojo".equals(color) ? 0 : 11;
        double cx = x0 + (col + 4) * c + (numero % 2 == 0 ? -c * 0.8 : c * 0.8);
        double cy = y0 + (fila + 4) * c + (numero < 2 ? -c * 0.8 : c * 0.8);
        return new double[]{cx, cy};
    }

    private double[] enMeta(String color, int i, int x0, int y0, int c) {
        double mx = x0 + 9.5 * c;
        double my = y0 + 9.5 * c;
        double d = c * 0.9;
        double s = (i - 1.5) * c * 0.5;
        if ("Azul".equals(color)) {
            return new double[]{mx + s, my - d};
        }
        if ("Amarillo".equals(color)) {
            return new double[]{mx + d, my + s};
        }
        if ("Verde".equals(color)) {
            return new double[]{mx + s, my + d};
        }
        return new double[]{mx - d, my + s};
    }

    private void ficha(Graphics2D g, double[] centro, double r, Color color, int numero, boolean movible) {
        if (movible) {
            g.setColor(Color.BLACK);
            g.setStroke(new BasicStroke(3f));
            g.draw(new Ellipse2D.Double(centro[0] - r - 4, centro[1] - r - 4, 2 * r + 8, 2 * r + 8));
        }
        g.setColor(color.darker());
        g.fill(new Ellipse2D.Double(centro[0] - r, centro[1] - r, 2 * r, 2 * r));
        g.setColor(color);
        g.fill(new Ellipse2D.Double(centro[0] - r * 0.75, centro[1] - r * 0.75, 1.5 * r, 1.5 * r));
        g.setColor(Color.BLACK);
        g.setStroke(new BasicStroke(1.2f));
        g.draw(new Ellipse2D.Double(centro[0] - r, centro[1] - r, 2 * r, 2 * r));
        g.setFont(new Font("SansSerif", Font.BOLD, (int) Math.max(8, r)));
        String t = String.valueOf(numero + 1);
        g.setColor("Amarillo".equals(nombreColor(color)) ? Color.BLACK : Color.WHITE);
        g.drawString(t, (float) (centro[0] - r * 0.28), (float) (centro[1] + r * 0.35));
    }

    private static String nombreColor(Color c) {
        return c.equals(Estilo.AMARILLO) ? "Amarillo" : "";
    }

    private static Color aclarar(Color c) {
        return new Color((c.getRed() + 255) / 2, (c.getGreen() + 255) / 2, (c.getBlue() + 255) / 2);
    }
}
