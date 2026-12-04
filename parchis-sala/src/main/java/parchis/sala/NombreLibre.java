package parchis.sala;

import parchis.interfaces.SalaException;
import parchis.interfaces.SalaException.Flujo;

/** CU-01 alterno: no puede haber dos jugadores con el mismo nombre en la sala. */
class NombreLibre implements ValidacionRegistro {

    @Override
    public void validar(JugadorEnSala jugador, EstadoSala sala) throws SalaException {
        if (sala.buscar(jugador.getNombre()) != null) {
            throw new SalaException(Flujo.CU01_NOMBRE_REPETIDO,
                    "Ya hay un jugador llamado " + jugador.getNombre() + " en la sala. Usa otro nombre.");
        }
    }
}
