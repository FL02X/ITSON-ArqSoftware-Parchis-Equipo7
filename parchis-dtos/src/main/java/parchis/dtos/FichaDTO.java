package parchis.dtos;

import java.io.Serializable;

/**
 * Una ficha del tablero. avance: -1 en casa, 0 a 63 en el anillo, 64 a 70 en el pasillo, 71 en la meta.
 * Inmutable y serializable: viaja entre capas sin logica de negocio.
 */
public class FichaDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private final int numero;
    private final String color;
    private final int avance;
    private final int casilla;
    private final EstadoFicha estado;

    public FichaDTO(int numero, String color, int avance, int casilla, EstadoFicha estado) {
        this.numero = numero;
        this.color = color;
        this.avance = avance;
        this.casilla = casilla;
        this.estado = estado;
    }

    public int getNumero() {
        return numero;
    }

    public String getColor() {
        return color;
    }

    public int getAvance() {
        return avance;
    }

    public int getCasilla() {
        return casilla;
    }

    public EstadoFicha getEstado() {
        return estado;
    }

}
