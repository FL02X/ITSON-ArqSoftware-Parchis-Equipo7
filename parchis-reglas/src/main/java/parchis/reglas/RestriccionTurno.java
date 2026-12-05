package parchis.reglas;

import java.util.List;

/**
 * Reglas que obligan a mover ciertas fichas (CU-03): sacar ficha con 5 o abrir la barrera con dobles.
 * Reciben las fichas que pueden moverse y regresan las que el jugador debe usar.
 */
interface RestriccionTurno {

    List<Ficha> filtrar(Partida partida, JugadorPartida jugador, Tirada tirada, List<Ficha> candidatas);
}
