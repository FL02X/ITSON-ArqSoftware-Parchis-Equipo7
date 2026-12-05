package parchis.presentacion;

import parchis.dtos.EstadoJuegoDTO;
import parchis.dtos.JugadorPartidaDTO;
import parchis.dtos.PerfilDTO;
import parchis.interfaces.ReglasParchisException;

import javax.swing.JButton;
import javax.swing.JLabel;
import java.awt.Color;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/** Storyboard 8 (CU-05): "EL GANADOR ES" y, al confirmar, las estadisticas guardadas en MySQL. */
class GanadorView extends Tarjeta {

    private static final long serialVersionUID = 1L;
    private final JLabel ganador = Estilo.etiqueta(" ", Estilo.GRANDE);
    private final JLabel detalle = Estilo.etiqueta(" ", Estilo.NORMAL);
    private final JLabel estadisticas = Estilo.etiqueta(" ", Estilo.TITULO);
    private final JButton confirmar = Estilo.boton("Confirmar");
    private final JButton salir = Estilo.boton("Salir");

    GanadorView(final ControlPartida control) {
        agregar(Estilo.etiqueta("EL GANADOR ES:", Estilo.TITULO), 0);
        agregar(ganador, 20);
        detalle.setForeground(Estilo.TEXTO_SUAVE);
        agregar(detalle, 12);
        agregar(confirmar, 26);
        agregar(estadisticas, 22);
        agregar(salir, 16);
        salir.setVisible(false);
        confirmar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                try {
                    PerfilDTO p = control.estadisticas();
                    estadisticas.setForeground(Estilo.TEXTO);
                    estadisticas.setText(p == null ? "No hay perfil guardado." : "<html><div style='text-align:center'>"
                            + "Tus estadisticas, " + p.getNombre() + ":<br>partidas jugadas: " + p.getPartidasJugadas()
                            + "<br>partidas ganadas: " + p.getPartidasGanadas() + "</div></html>");
                } catch (ReglasParchisException ex) {
                    estadisticas.setForeground(new Color(0xB00020));
                    estadisticas.setText("<html><div style='width:320px;text-align:center'>" + ex.getMessage()
                            + "</div></html>");
                }
                confirmar.setVisible(false);
                salir.setVisible(true);
            }
        });
        salir.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                control.salir();
                System.exit(0);
            }
        });
    }

    void mostrar(EstadoJuegoDTO e) {
        ganador.setText(e.getGanador() == null ? "-" : e.getGanador().toUpperCase());
        JugadorPartidaDTO yo = e.getJugadorLocal();
        if (yo != null && yo.isAbandono()) {
            detalle.setText("Abandonaste la partida.");
        } else if (yo != null && yo.getNombre().equals(e.getGanador())) {
            detalle.setText("¡Ganaste!");
        } else {
            detalle.setText(e.getMensaje());
        }
    }
}
