package parchis.sala;

import parchis.interfaces.SalaException;
import parchis.interfaces.SalaException.Flujo;

/** CU-01 alterno: cada color lo tiene un solo jugador. */
class ColorLibre implements ValidacionRegistro {

    @Override
    public void validar(JugadorEnSala jugador, EstadoSala sala) throws SalaException {
        if (!EstadoSala.COLORES.contains(jugador.getColor()) || sala.colorOcupado(jugador.getColor())) {
            throw new SalaException(Flujo.CU01_COLOR_OCUPADO, "El color " + jugador.getColor() + " no esta libre.");
        }
    }
}
