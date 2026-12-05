package parchis.sala;

import parchis.interfaces.SalaException;
import parchis.interfaces.SalaException.Flujo;

/** CU-02 alterno: solo quien creo la sala puede empezar la partida. */
class SoloAnfitrion implements ValidacionInicio {

    @Override
    public void validar(String solicitante, EstadoSala sala) throws SalaException {
        JugadorEnSala j = sala.buscar(solicitante);
        if (j == null || !j.isAnfitrion()) {
            throw new SalaException(Flujo.CU02_NO_ES_ANFITRION, "Solo quien creo la sala puede empezar la partida.");
        }
    }
}
