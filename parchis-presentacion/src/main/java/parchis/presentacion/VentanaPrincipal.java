package parchis.presentacion;

import parchis.dtos.EstadoJuegoDTO;
import parchis.dtos.JugadorPartidaDTO;
import parchis.dtos.SalaDTO;

import javax.swing.JFrame;
import javax.swing.JPanel;
import java.awt.CardLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

/** La ventana del juego: cambia entre las pantallas del storyboard. */
class VentanaPrincipal extends JFrame {

    private static final long serialVersionUID = 1L;
    private final CardLayout tarjetas = new CardLayout();
    private final JPanel contenido = new JPanel(tarjetas);
    private final ControlSala controlSala;
    private final CrearSalaView crear;
    private final GanadorView ganador;
    private boolean enPartida;
    private boolean terminada;

    VentanaPrincipal() {
        super("Parchis en red");
        SalaModel salaModel = new SalaModel();
        PartidaModel partidaModel = new PartidaModel();
        controlSala = new ControlSala(salaModel, partidaModel);
        final ControlPartida controlPartida = new ControlPartida();

        SalaView sala = new SalaView(controlSala);
        TableroView tablero = new TableroView(controlPartida);
        crear = new CrearSalaView(this, controlSala);
        ganador = new GanadorView(controlPartida);
        salaModel.agregarVista(sala);
        salaModel.agregarVista(new SalaModel.Vista() {
            @Override
            public void mostrar(SalaDTO s) {
                if (s != null && s.isIniciada() && !enPartida) {
                    enPartida = true;
                    tarjetas.show(contenido, "tablero");
                }
            }
        });
        partidaModel.agregarVista(tablero);
        partidaModel.agregarVista(new PartidaModel.Vista() {
            @Override
            public void mostrar(EstadoJuegoDTO e) {
                JugadorPartidaDTO yo = e.getJugadorLocal();
                boolean salgo = e.isTerminada() || (yo != null && yo.isAbandono());
                if (salgo && !terminada) {
                    terminada = true;
                    ganador.mostrar(e);
                    tarjetas.show(contenido, "ganador");
                } else if (terminada) {
                    ganador.mostrar(e);
                }
            }
        });

        contenido.add(new NombreView(this, controlSala), "nombre");
        contenido.add(new MenuSalaView(this), "menu");
        contenido.add(crear, "crear");
        contenido.add(new UnirseSalaView(this, controlSala), "unirse");
        contenido.add(sala, "sala");
        contenido.add(tablero, "tablero");
        contenido.add(ganador, "ganador");
        setContentPane(contenido);
        setSize(1000, 720);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                if (enPartida && !terminada) {
                    try {
                        controlPartida.abandonar();
                    } catch (Exception ignorada) {
                        // ya habia abandonado o no hay partida
                    }
                }
                controlPartida.salir();
                System.exit(0);
            }
        });
    }

    void mostrarNombre() {
        tarjetas.show(contenido, "nombre");
    }

    void mostrarMenuSala() {
        controlSala.cancelar();
        tarjetas.show(contenido, "menu");
    }

    void mostrarCrear() {
        crear.preparar(controlSala);
        tarjetas.show(contenido, "crear");
    }

    void mostrarUnirse() {
        tarjetas.show(contenido, "unirse");
    }

    void mostrarSala() {
        setTitle("Parchis en red - " + controlSala.getNombre());
        tarjetas.show(contenido, "sala");
    }
}
