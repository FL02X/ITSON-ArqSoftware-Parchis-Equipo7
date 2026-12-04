package parchis.sala;

import parchis.interfaces.SalaException;
import parchis.interfaces.SalaException.Flujo;

/** CU-01 alterno: no se puede entrar a una sala cuya partida ya empezo. */
class SalaAbierta implements ValidacionRegistro {

    @Override
    public void validar(JugadorEnSala jugador, EstadoSala sala) throws SalaException {
        if (sala.isIniciada()) {
            throw new SalaException(Flujo.CU01_PARTIDA_INICIADA, "La partida de esta sala ya empezo.");
        }
    }
}
