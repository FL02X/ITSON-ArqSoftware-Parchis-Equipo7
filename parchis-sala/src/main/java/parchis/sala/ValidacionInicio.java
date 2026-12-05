package parchis.sala;

import parchis.interfaces.SalaException;

/** Una condicion para iniciar la partida (CU-02). */
interface ValidacionInicio {

    void validar(String solicitante, EstadoSala sala) throws SalaException;
}
