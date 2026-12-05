package parchis.reglas;

import parchis.interfaces.ReglasParchisException;
import parchis.interfaces.ReglasParchisException.Flujo;

/** CU-03: no se puede jugar si la partida no ha empezado o ya termino. */
class PartidaIniciada implements ValidacionTurno {

    @Override
    public void validar(String jugador, Partida partida) throws ReglasParchisException {
        if (partida == null) {
            throw new ReglasParchisException(Flujo.CU03_PARTIDA_NO_INICIADA, "La partida todavia no empieza.");
        }
        if (partida.terminada()) {
            throw new ReglasParchisException(Flujo.CU05_PARTIDA_TERMINADA,
                    "La partida ya termino. Gano " + partida.getGanador() + ".");
        }
    }
}
