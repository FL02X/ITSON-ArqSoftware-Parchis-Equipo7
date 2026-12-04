package parchis.dtos;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Foto completa de la partida que la presentacion dibuja (CU-03, CU-04, CU-05).
 * Inmutable y serializable: viaja entre capas sin logica de negocio.
 */
public class EstadoJuegoDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private final List<JugadorPartidaDTO> jugadores;
    private final String jugadorEnTurno;
    private final int dado1;
    private final int dado2;
    private final FasePartida fase;
    private final int pasosPendientes;
    private final List<Integer> fichasMovibles;
    private final String ganador;
    private final String mensaje;

    public EstadoJuegoDTO(List<JugadorPartidaDTO> jugadores, String jugadorEnTurno, int dado1, int dado2, FasePartida fase, int pasosPendientes, List<Integer> fichasMovibles, String ganador, String mensaje) {
        this.jugadores = jugadores == null ? Collections.<JugadorPartidaDTO>emptyList() : Collections.unmodifiableList(new ArrayList<JugadorPartidaDTO>(jugadores));
        this.jugadorEnTurno = jugadorEnTurno;
        this.dado1 = dado1;
        this.dado2 = dado2;
        this.fase = fase;
        this.pasosPendientes = pasosPendientes;
        this.fichasMovibles = fichasMovibles == null ? Collections.<Integer>emptyList() : Collections.unmodifiableList(new ArrayList<Integer>(fichasMovibles));
        this.ganador = ganador;
        this.mensaje = mensaje;
    }

    public List<JugadorPartidaDTO> getJugadores() {
        return jugadores;
    }

    public String getJugadorEnTurno() {
        return jugadorEnTurno;
    }

    /** Primer dado del ultimo lanzamiento (0 si aun nadie lanza). */
    public int getDado1() {
        return dado1;
    }

    public int getDado2() {
        return dado2;
    }

    public FasePartida getFase() {
        return fase;
    }

    public int getPasosPendientes() {
        return pasosPendientes;
    }

    public List<Integer> getFichasMovibles() {
        return fichasMovibles;
    }

    public String getGanador() {
        return ganador;
    }

    public String getMensaje() {
        return mensaje;
    }

    /** El jugador con ese nombre, o null. */
    public JugadorPartidaDTO getJugador(String nombre) {
        for (JugadorPartidaDTO j : jugadores) {
            if (j.getNombre().equals(nombre)) {
                return j;
            }
        }
        return null;
    }

    /** El jugador de esta computadora, o null. */
    public JugadorPartidaDTO getJugadorLocal() {
        for (JugadorPartidaDTO j : jugadores) {
            if (j.isLocal()) {
                return j;
            }
        }
        return null;
    }

    public boolean isTerminada() {
        return fase == FasePartida.TERMINADA;
    }

}
