package parchis.reglas;

import java.util.ArrayList;
import java.util.List;

/** Con un 5 (en un dado o en la suma), si tiene fichas en casa y puede sacarlas, debe sacar una. */
class ObligaSalirConCinco implements RestriccionTurno {

    @Override
    public List<Ficha> filtrar(Partida partida, JugadorPartida jugador, Tirada tirada, List<Ficha> candidatas) {
        List<Ficha> salidas = new ArrayList<Ficha>();
        for (Ficha f : candidatas) {
            if (f.enCasa()) {
                salidas.add(f);
            }
        }
        return salidas.isEmpty() ? candidatas : salidas;
    }
}
