package parchis.sala;

import parchis.dtos.JugadorDTO;
import parchis.dtos.SalaDTO;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** Los jugadores inscritos, la capacidad elegida por el anfitrion y si la partida ya empezo. */
class EstadoSala {

    /** Orden en que se reparten los colores al unirse (esquinas del tablero del storyboard). */
    static final List<String> COLORES = Arrays.asList("Azul", "Amarillo", "Rojo", "Verde");

    private final List<JugadorEnSala> jugadores = new ArrayList<JugadorEnSala>();
    private int capacidad;
    private boolean iniciada;

    EstadoSala(int capacidad) {
        this.capacidad = capacidad;
    }

    List<JugadorEnSala> getJugadores() {
        return jugadores;
    }

    int getCapacidad() {
        return capacidad;
    }

    boolean isIniciada() {
        return iniciada;
    }

    void iniciar() {
        iniciada = true;
    }

    JugadorEnSala buscar(String nombre) {
        for (JugadorEnSala j : jugadores) {
            if (j.getNombre().equalsIgnoreCase(nombre)) {
                return j;
            }
        }
        return null;
    }

    boolean colorOcupado(String color) {
        for (JugadorEnSala j : jugadores) {
            if (j.getColor().equals(color)) {
                return true;
            }
        }
        return false;
    }

    String primerColorLibre() {
        for (String c : COLORES) {
            if (!colorOcupado(c)) {
                return c;
            }
        }
        return null;
    }

    void agregar(JugadorEnSala j) {
        jugadores.add(j);
    }

    /** Reemplaza la lista con la que manda el anfitrion. */
    void reemplazar(int capacidad, boolean iniciada, List<JugadorEnSala> lista) {
        this.capacidad = capacidad;
        this.iniciada = iniciada;
        jugadores.clear();
        jugadores.addAll(lista);
    }

    List<JugadorDTO> aDTOs(String nombreLocal) {
        List<JugadorDTO> res = new ArrayList<JugadorDTO>();
        for (JugadorEnSala j : jugadores) {
            res.add(j.aDTO(nombreLocal));
        }
        return res;
    }

    SalaDTO aDTO(String nombreLocal, String codigo, String mensaje) {
        return new SalaDTO(aDTOs(nombreLocal), iniciada, nombreLocal, codigo, capacidad, mensaje);
    }

    /** capacidad|iniciada|j1;j2;... */
    String codificar() {
        StringBuilder sb = new StringBuilder();
        sb.append(capacidad).append('|').append(iniciada ? "1" : "0").append('|');
        for (int i = 0; i < jugadores.size(); i++) {
            if (i > 0) {
                sb.append(';');
            }
            sb.append(jugadores.get(i).codificar());
        }
        return sb.toString();
    }

    static List<JugadorEnSala> decodificarLista(String texto) {
        List<JugadorEnSala> res = new ArrayList<JugadorEnSala>();
        if (texto == null || texto.isEmpty()) {
            return res;
        }
        for (String parte : texto.split(";")) {
            JugadorEnSala j = JugadorEnSala.decodificar(parte);
            if (j != null) {
                res.add(j);
            }
        }
        return res;
    }
}
