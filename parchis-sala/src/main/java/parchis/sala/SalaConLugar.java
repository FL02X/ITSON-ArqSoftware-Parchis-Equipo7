package parchis.sala;

import parchis.interfaces.SalaException;
import parchis.interfaces.SalaException.Flujo;

/** CU-01 alterno: la sala admite tantos jugadores como eligio el anfitrion. */
class SalaConLugar implements ValidacionRegistro {

    @Override
    public void validar(JugadorEnSala jugador, EstadoSala sala) throws SalaException {
        if (sala.getJugadores().size() >= sala.getCapacidad()) {
            throw new SalaException(Flujo.CU01_SALA_LLENA,
                    "La sala esta llena (" + sala.getCapacidad() + " jugadores).");
        }
    }
}
