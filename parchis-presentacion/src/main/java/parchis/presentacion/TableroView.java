package parchis.presentacion;

import parchis.dtos.EstadoJuegoDTO;
import parchis.dtos.FasePartida;
import parchis.dtos.JugadorPartidaDTO;
import parchis.interfaces.ReglasParchisException;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/**
 * Storyboard 6 (CU-03 y CU-04): el tablero, los dados y el boton para abandonar.
 * Solo el jugador en turno puede lanzar; luego hace clic en una de sus fichas marcadas.
 */
class TableroView extends JPanel implements PartidaModel.Vista {

    private static final long serialVersionUID = 1L;
    private final ControlPartida control;
    private final TableroDibujo tablero = new TableroDibujo();
    private final JLabel turno = new JLabel(" ");
    private final JLabel dados = new JLabel();
    private final JTextArea mensaje = new JTextArea(5, 20);
    private final JButton lanzar = Estilo.boton("LANZAR DADOS");
    private final JButton abandonar = Estilo.boton("ABANDONAR PARTIDA");
    private final JPanel jugadores = new JPanel();
    private final JCheckBox usarPrueba = new JCheckBox("Elegir dados (modo prueba)");
    private final JComboBox<Integer> prueba1 = new JComboBox<Integer>(new Integer[]{1, 2, 3, 4, 5, 6});
    private final JComboBox<Integer> prueba2 = new JComboBox<Integer>(new Integer[]{1, 2, 3, 4, 5, 6});

    TableroView(final ControlPartida control) {
        super(new BorderLayout(10, 0));
        this.control = control;
        setBackground(Estilo.FONDO);
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        add(tablero, BorderLayout.CENTER);
        add(lateral(), BorderLayout.EAST);

        tablero.setEscucha(new TableroDibujo.AlElegirFicha() {
            @Override
            public void elegida(int numero) {
                try {
                    control.moverFicha(numero);
                } catch (ReglasParchisException ex) {
                    aviso(ex.getMessage());
                }
            }
        });
        lanzar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                lanzarDados();
            }
        });
        abandonar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                confirmarAbandono();
            }
        });
    }

    private JPanel lateral() {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBackground(Estilo.PANEL);
        p.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        p.setPreferredSize(new Dimension(300, 640));
        turno.setFont(Estilo.TITULO);
        mensaje.setFont(Estilo.NORMAL);
        mensaje.setLineWrap(true);
        mensaje.setWrapStyleWord(true);
        mensaje.setEditable(false);
        mensaje.setBackground(Estilo.FONDO);
        mensaje.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        jugadores.setLayout(new BoxLayout(jugadores, BoxLayout.Y_AXIS));
        jugadores.setBackground(Estilo.PANEL);
        for (Component c : new Component[]{turno, dados, mensaje, lanzar, jugadores, abandonar}) {
            ((javax.swing.JComponent) c).setAlignmentX(Component.LEFT_ALIGNMENT);
        }
        mensaje.setMaximumSize(new Dimension(300, 140));
        p.add(turno);
        p.add(Box.createVerticalStrut(12));
        p.add(dados);
        p.add(Box.createVerticalStrut(12));
        p.add(mensaje);
        p.add(Box.createVerticalStrut(12));
        p.add(lanzar);
        p.add(Box.createVerticalStrut(18));
        p.add(jugadores);
        p.add(Box.createVerticalGlue());
        if (control.modoPrueba()) {
            JPanel pr = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
            pr.setBackground(Estilo.PANEL);
            pr.setAlignmentX(Component.LEFT_ALIGNMENT);
            usarPrueba.setBackground(Estilo.PANEL);
            pr.add(prueba1);
            pr.add(prueba2);
            p.add(usarPrueba);
            p.add(pr);
            p.add(Box.createVerticalStrut(12));
        }
        p.add(abandonar);
        return p;
    }

    /** CU-03: lanza los dados y muestra el resultado como en el storyboard. */
    private void lanzarDados() {
        if (control.modoPrueba() && usarPrueba.isSelected()) {
            control.forzarDados((Integer) prueba1.getSelectedItem(), (Integer) prueba2.getSelectedItem());
        }
        try {
            EstadoJuegoDTO e = control.lanzarDados();
            new ResultadoDadosDialog(this, e.getDado1(), e.getDado2(), e.getMensaje()).setVisible(true);
        } catch (ReglasParchisException ex) {
            aviso(ex.getMessage());
        }
    }

    /** CU-04: confirma y abandona. */
    private void confirmarAbandono() {
        int r = JOptionPane.showConfirmDialog(this,
                "Si abandonas, la partida cuenta como jugada y no ganada. ¿Seguro que quieres salir?",
                "Abandonar partida", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (r != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            control.abandonar();
        } catch (ReglasParchisException ex) {
            aviso(ex.getMessage());
        }
    }

    private void aviso(String texto) {
        JOptionPane.showMessageDialog(this, texto, "No se puede", JOptionPane.WARNING_MESSAGE);
    }

    @Override
    public void mostrar(EstadoJuegoDTO e) {
        if (e == null) {
            return;
        }
        tablero.mostrar(e);
        JugadorPartidaDTO yo = e.getJugadorLocal();
        boolean miTurno = yo != null && !yo.isAbandono() && yo.getNombre().equals(e.getJugadorEnTurno());
        JugadorPartidaDTO enTurno = e.getJugador(e.getJugadorEnTurno());
        turno.setText(e.isTerminada() ? "Partida terminada"
                : (miTurno ? "Es tu turno" : "Turno de " + e.getJugadorEnTurno()));
        turno.setIcon(enTurno == null ? null : new IconoPersona(Estilo.color(enTurno.getColor())));
        dados.setIcon(e.getDado1() > 0 ? new IconoDados(e.getDado1(), e.getDado2(), 46) : null);
        dados.setText(e.getDado1() > 0 ? "  " + (e.getDado1() + e.getDado2()) : "");
        dados.setFont(Estilo.GRANDE);
        String texto = e.getMensaje();
        if (miTurno && e.getFase() == FasePartida.MOVER_FICHA) {
            texto += "\nHaz clic en una de tus fichas marcadas (avanza " + e.getPasosPendientes() + ").";
        }
        mensaje.setText(texto);
        lanzar.setEnabled(miTurno && e.getFase() == FasePartida.LANZAR_DADO);
        abandonar.setEnabled(yo != null && !yo.isAbandono() && !e.isTerminada());
        jugadores.removeAll();
        for (JugadorPartidaDTO j : e.getJugadores()) {
            JLabel l = new JLabel(j.getNombre() + (j.isLocal() ? " (tu)" : "") + "  -  "
                    + (j.isAbandono() ? "abandono" : j.getFichasEnMeta() + " de 4 en meta"),
                    new IconoPersona(Estilo.color(j.getColor())), JLabel.LEFT);
            l.setFont(Estilo.NORMAL);
            l.setIconTextGap(10);
            jugadores.add(l);
        }
        jugadores.revalidate();
        jugadores.repaint();
    }
}
