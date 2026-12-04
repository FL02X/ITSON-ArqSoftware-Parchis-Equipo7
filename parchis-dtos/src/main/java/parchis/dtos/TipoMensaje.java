package parchis.dtos;

/**
 * Tipos de mensaje entre computadoras.
 * TEXTO es del prototipo del Hito 2A; los demas son del juego.
 */
public enum TipoMensaje {
    /** Texto libre del prototipo P2P. */
    TEXTO,
    /** CU-01: un jugador se registra en la sala. */
    UNIRSE,
    /** CU-01: el anfitrion le manda la sala completa a quien se acaba de unir. */
    SALA,
    /** CU-02: el anfitrion inicia la partida. */
    INICIAR,
    /** CU-03: el jugador en turno lanzo el dado; el valor viaja en el mensaje. */
    DADO,
    /** CU-03: el jugador en turno movio una ficha. */
    MOVER,
    /** CU-04: un jugador abandona la partida. */
    ABANDONAR
}
