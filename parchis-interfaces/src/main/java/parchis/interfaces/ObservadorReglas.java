package parchis.interfaces;

import parchis.dtos.EstadoJuegoDTO;

/** Recibe la partida cada vez que cambia, en esta computadora o por un mensaje de otra. */
public interface ObservadorReglas {

    void juegoActualizado(EstadoJuegoDTO estado);
}
