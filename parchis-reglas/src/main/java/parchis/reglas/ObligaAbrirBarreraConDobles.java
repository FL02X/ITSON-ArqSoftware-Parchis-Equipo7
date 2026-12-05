package parchis.reglas;

import java.util.ArrayList;
import java.util.List;

/** Con dobles, si tiene una barrera y puede abrirla, esta obligado a mover una ficha de la barrera. */
class ObligaAbrirBarreraConDobles implements RestriccionTurno {

    @Override
    public List<Ficha> filtrar(Partida partida, JugadorPartida jugador, Tirada tirada, List<Ficha> candidatas) {
        if (!tirada.dobles()) {
            return candidatas;
        }
        List<Ficha> deBarrera = new ArrayList<Ficha>();
        for (Ficha f : candidatas) {
            if (!f.enCasa() && partida.ocupantes(f.getColor(), f.getAvance()).size() >= 2
                    && partida.esBarreraPropia(f)) {
                deBarrera.add(f);
            }
        }
        return deBarrera.isEmpty() ? candidatas : deBarrera;
    }
}
