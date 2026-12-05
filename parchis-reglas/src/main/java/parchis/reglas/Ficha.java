package parchis.reglas;

import parchis.dtos.EstadoFicha;
import parchis.dtos.FichaDTO;

/** Una de las cuatro fichas de un jugador. */
class Ficha {

    private final String color;
    private final int numero;
    private int avance = Tablero.EN_CASA;
    /** Orden de llegada a su casilla; sirve para decidir a quien se come al salir. */
    private long llegada;

    Ficha(String color, int numero) {
        this.color = color;
        this.numero = numero;
    }

    String getColor() {
        return color;
    }

    int getNumero() {
        return numero;
    }

    int getAvance() {
        return avance;
    }

    long getLlegada() {
        return llegada;
    }

    void mover(int nuevoAvance, long orden) {
        this.avance = nuevoAvance;
        this.llegada = orden;
    }

    void aCasa() {
        this.avance = Tablero.EN_CASA;
    }

    boolean enCasa() {
        return avance == Tablero.EN_CASA;
    }

    boolean enMeta() {
        return avance == Tablero.META;
    }

    boolean enAnillo() {
        return Tablero.enAnillo(avance);
    }

    boolean enPasillo() {
        return Tablero.enPasillo(avance);
    }

    /** Casilla del anillo donde esta, o 0 si no esta en el anillo. */
    int casilla() {
        return enAnillo() ? Tablero.casilla(color, avance) : 0;
    }

    EstadoFicha estado() {
        if (enCasa()) {
            return EstadoFicha.CASA;
        }
        if (enMeta()) {
            return EstadoFicha.META;
        }
        return enPasillo() ? EstadoFicha.PASILLO : EstadoFicha.ANILLO;
    }

    FichaDTO aDTO() {
        int posicion = enAnillo() ? casilla() : (enPasillo() ? avance - Tablero.ULTIMO_DEL_ANILLO : 0);
        return new FichaDTO(numero, color, avance, posicion, estado());
    }
}
