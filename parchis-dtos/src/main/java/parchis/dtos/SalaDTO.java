package parchis.dtos;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Estado de la sala de espera: jugadores inscritos y si la partida ya empezo (CU-01, CU-02).
 * Inmutable y serializable: viaja entre capas sin logica de negocio.
 */
public class SalaDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private final List<JugadorDTO> jugadores;
    private final boolean iniciada;
    private final String nombreLocal;
    private final String codigo;
    private final int capacidad;
    private final String mensaje;

    public SalaDTO(List<JugadorDTO> jugadores, boolean iniciada, String nombreLocal, String codigo, int capacidad, String mensaje) {
        this.jugadores = jugadores == null ? Collections.<JugadorDTO>emptyList() : Collections.unmodifiableList(new ArrayList<JugadorDTO>(jugadores));
        this.iniciada = iniciada;
        this.nombreLocal = nombreLocal;
        this.codigo = codigo;
        this.capacidad = capacidad;
        this.mensaje = mensaje;
    }

    public List<JugadorDTO> getJugadores() {
        return jugadores;
    }

    public boolean isIniciada() {
        return iniciada;
    }

    public String getNombreLocal() {
        return nombreLocal;
    }

    /** Codigo que los demas escriben para unirse (CU-01). */
    public String getCodigo() {
        return codigo;
    }

    /** Numero de jugadores que eligio el anfitrion al crear la sala. */
    public int getCapacidad() {
        return capacidad;
    }

    public String getMensaje() {
        return mensaje;
    }

    /** El jugador de esta computadora, o null si aun no se registra. */
    public JugadorDTO getJugadorLocal() {
        for (JugadorDTO j : jugadores) {
            if (j.isLocal()) {
                return j;
            }
        }
        return null;
    }

}
