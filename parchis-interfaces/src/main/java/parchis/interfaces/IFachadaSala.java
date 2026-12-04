package parchis.interfaces;

import parchis.dtos.SalaDTO;

/**
 * Fachada del subsistema Sala: CU-01 Registrarse y unirse a la sala y CU-02 Iniciar partida.
 * La presentacion solo conoce esta interfaz; la implementacion la entrega la fabrica.
 */
public interface IFachadaSala {

    int MINIMO_JUGADORES = 2;
    int MAXIMO_JUGADORES = 4;

    /**
     * CU-01. Registra al jugador de esta computadora en la sala, guarda o carga su perfil
     * en MySQL y avisa a las demas computadoras.
     *
     * @throws SalaException flujos alternos: nombre invalido o repetido, color ocupado,
     *                       sala llena, partida ya iniciada o error con el perfil.
     */
    SalaDTO registrarJugador(String nombre, String color, String avatar) throws SalaException;

    /**
     * CU-02. El anfitrion inicia la partida con los jugadores de la sala.
     *
     * @throws SalaException si no es el anfitrion o hay menos de dos jugadores.
     */
    void iniciarPartida() throws SalaException;

    SalaDTO obtenerSala();

    void agregarObservador(ObservadorSala observador);
}
