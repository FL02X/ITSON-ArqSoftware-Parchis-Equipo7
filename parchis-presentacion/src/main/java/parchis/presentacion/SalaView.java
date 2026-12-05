package parchis.presentacion;

import parchis.dtos.JugadorDTO;
import parchis.dtos.SalaDTO;
import parchis.interfaces.SalaException;

import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import java.awt.Dimension;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/** Storyboard 5 (CU-01 y CU-02): jugadores de la sala y EMPEZAR PARTIDA. */
class SalaView extends Tarjeta implements SalaModel.Vista {

    private static final long serialVersionUID = 1L;
    private final JLabel codigo = Estilo.etiqueta(" ", Estilo.TITULO);
    private final JPanel lista = new JPanel();
    private final JLabel estado = Estilo.etiqueta(" ", Estilo.NORMAL);
    private final JButton empezar = Estilo.boton("EMPEZAR PARTIDA");

    SalaView(final ControlSala control) {
        agregar(codigo, 0);
        lista.setLayout(new BoxLayout(lista, BoxLayout.Y_AXIS));
        lista.setBackground(Estilo.PANEL);
        lista.setPreferredSize(new Dimension(300, 4 * 52));
        agregar(lista, 16);
        estado.setForeground(Estilo.TEXTO_SUAVE);
        agregar(estado, 10);
        agregar(empezar, 16);
        empezar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                try {
                    control.iniciarPartida();
                } catch (SalaException ex) {
                    JOptionPane.showMessageDialog(SalaView.this, ex.getMessage(), "No se puede empezar",
                            JOptionPane.WARNING_MESSAGE);
                }
            }
        });
    }

    @Override
    public void mostrar(SalaDTO sala) {
        if (sala == null) {
            return;
        }
        codigo.setText("CODIGO DE SALA: " + sala.getCodigo() + "   (" + sala.getJugadores().size() + " de "
                + sala.getCapacidad() + ")");
        lista.removeAll();
        for (JugadorDTO j : sala.getJugadores()) {
            JLabel fila = new JLabel(j.getNombre().toUpperCase() + (j.isAnfitrion() ? "  (anfitrion)" : "")
                    + (j.isLocal() ? "  - tu" : ""), new IconoPersona(Estilo.color(j.getColor())), JLabel.LEFT);
            fila.setFont(Estilo.TITULO);
            fila.setIconTextGap(26);
            fila.setBorder(new EmptyBorder(6, 10, 6, 10));
            lista.add(fila);
        }
        lista.revalidate();
        lista.repaint();
        JugadorDTO yo = sala.getJugadorLocal();
        boolean soyAnfitrion = yo != null && yo.isAnfitrion();
        empezar.setVisible(soyAnfitrion);
        estado.setText(soyAnfitrion ? "Comparte el codigo y empieza cuando esten todos."
                : "Esperando a que el anfitrion empiece la partida...");
    }
}
