package parchis.reglas;

import parchis.interfaces.ReglasParchisException;
import parchis.interfaces.ReglasParchisException.Flujo;

/** CU-04: quien ya abandono no puede volver a jugar ni abandonar otra vez. */
class JugadorActivo implements ValidacionTurno {

    @Override
    public void validar(String jugador, Partida partida) throws ReglasParchisException {
        JugadorPartida j = partida.jugador(jugador);
        if (j == null || j.isAbandono()) {
            throw new ReglasParchisException(Flujo.CU04_YA_ABANDONO, "Ya abandonaste esta partida.");
        }
    }
}
