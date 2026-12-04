package parchis.interfaces;

import parchis.dtos.SalaDTO;

/** Recibe los cambios de la sala (alguien se unio o la partida empezo). Patron Observer. */
public interface ObservadorSala {

    void salaActualizada(SalaDTO sala);
}
