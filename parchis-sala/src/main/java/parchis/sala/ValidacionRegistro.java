package parchis.sala;

import parchis.interfaces.SalaException;

/**
 * Una condicion para registrar a un jugador en la sala (CU-01).
 * Abierto-cerrado: una validacion nueva es una clase nueva en la lista, no otro if.
 */
interface ValidacionRegistro {

    void validar(JugadorEnSala jugador, EstadoSala sala) throws SalaException;
}
