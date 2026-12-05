package parchis.reglas;

import parchis.dtos.FichaDTO;
import parchis.dtos.JugadorPartidaDTO;

import java.util.ArrayList;
import java.util.List;

/** Un jugador dentro de la partida, con sus cuatro fichas. */
class JugadorPartida {

    private final String nombre;
    private final String color;
    private final String avatar;
    private final boolean local;
    private final List<Ficha> fichas = new ArrayList<Ficha>();
    private boolean abandono;

    JugadorPartida(String nombre, String color, String avatar, boolean local) {
        this.nombre = nombre;
        this.color = color;
        this.avatar = avatar;
        this.local = local;
        for (int i = 0; i < 4; i++) {
            fichas.add(new Ficha(color, i));
        }
    }

    String getNombre() {
        return nombre;
    }

    String getColor() {
        return color;
    }

    boolean isLocal() {
        return local;
    }

    boolean isAbandono() {
        return abandono;
    }

    void abandonar() {
        abandono = true;
        for (Ficha f : fichas) {
            f.aCasa();
        }
    }

    List<Ficha> getFichas() {
        return fichas;
    }

    Ficha ficha(int numero) {
        return numero >= 0 && numero < fichas.size() ? fichas.get(numero) : null;
    }

    boolean gano() {
        for (Ficha f : fichas) {
            if (!f.enMeta()) {
                return false;
            }
        }
        return true;
    }

    int fichasEnMeta() {
        int n = 0;
        for (Ficha f : fichas) {
            if (f.enMeta()) {
                n++;
            }
        }
        return n;
    }

    /** Suma de avances: sirve para ordenar a los perdedores en el resultado. */
    int avanceTotal() {
        int total = 0;
        for (Ficha f : fichas) {
            total += Math.max(0, f.getAvance() + 1);
        }
        return total;
    }

    JugadorPartidaDTO aDTO() {
        List<FichaDTO> dtos = new ArrayList<FichaDTO>();
        for (Ficha f : fichas) {
            dtos.add(f.aDTO());
        }
        return new JugadorPartidaDTO(nombre, color, avatar, local, abandono, dtos);
    }
}
