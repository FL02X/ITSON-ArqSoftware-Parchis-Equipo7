package parchis.sala;

import parchis.interfaces.IFachadaSala;
import parchis.interfaces.SalaException;
import parchis.interfaces.SalaException.Flujo;

/** CU-02 alterno: se necesitan al menos dos jugadores en la sala. */
class MinimoJugadores implements ValidacionInicio {

    @Override
    public void validar(String solicitante, EstadoSala sala) throws SalaException {
        if (sala.getJugadores().size() < IFachadaSala.MINIMO_JUGADORES) {
            throw new SalaException(Flujo.CU02_FALTAN_JUGADORES,
                    "Se necesitan al menos " + IFachadaSala.MINIMO_JUGADORES + " jugadores para empezar.");
        }
    }
}
