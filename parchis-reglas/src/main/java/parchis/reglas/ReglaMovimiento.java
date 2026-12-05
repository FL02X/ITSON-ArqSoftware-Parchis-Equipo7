package parchis.reglas;

/**
 * Una regla que decide si una ficha que ya esta en el tablero puede avanzar ciertos pasos (CU-03).
 * Abierto-cerrado: una regla nueva es una clase nueva en la lista de Partida, no otro if.
 */
interface ReglaMovimiento {

    boolean permite(Partida partida, Ficha ficha, int pasos);
}
