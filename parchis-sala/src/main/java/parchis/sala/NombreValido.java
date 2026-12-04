package parchis.sala;

import parchis.interfaces.SalaException;
import parchis.interfaces.SalaException.Flujo;

/** CU-01 alterno: el nombre debe tener de 3 a 20 letras, numeros o espacios. */
class NombreValido implements ValidacionRegistro {

    @Override
    public void validar(JugadorEnSala jugador, EstadoSala sala) throws SalaException {
        String n = jugador.getNombre();
        if (n == null || !n.matches("[\\p{L}0-9 ]{3,20}") || n.trim().length() != n.length()) {
            throw new SalaException(Flujo.CU01_NOMBRE_INVALIDO,
                    "El nombre debe tener de 3 a 20 letras o numeros, sin simbolos.");
        }
    }
}
