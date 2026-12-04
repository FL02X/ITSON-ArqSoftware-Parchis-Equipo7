package parchis.dtos;

/** En que paso del turno va la partida. */
public enum FasePartida {
    /** Aun no empieza: los jugadores estan en la sala. */
    SALA,
    /** El jugador en turno debe lanzar el dado. */
    LANZAR_DADO,
    /** El jugador en turno debe elegir que ficha mover (con el dado o con un premio de 20 o 10). */
    MOVER_FICHA,
    /** Alguien gano o solo queda un jugador. */
    TERMINADA
}
