package parchis.reglas;

import parchis.interfaces.ReglasParchisException;

/**
 * Una precondicion para que el jugador local actue en su turno (CU-03).
 * Abierto-cerrado: un flujo alterno nuevo es una clase nueva en la lista de FachadaReglas.
 */
interface ValidacionTurno {

    void validar(String jugador, Partida partida) throws ReglasParchisException;
}
