package parchis.reglas;

import parchis.interfaces.ReglasParchisException;
import parchis.interfaces.ReglasParchisException.Flujo;

/** CU-03, flujo alterno: solo juega el jugador en turno (un solo escritor en la red). */
class TurnoDelJugador implements ValidacionTurno {

    @Override
    public void validar(String jugador, Partida partida) throws ReglasParchisException {
        JugadorPartida enTurno = partida.enTurno();
        if (!enTurno.getNombre().equals(jugador)) {
            throw new ReglasParchisException(Flujo.CU03_NO_ES_SU_TURNO,
                    "No es tu turno. Le toca a " + enTurno.getNombre() + ".");
        }
    }
}
