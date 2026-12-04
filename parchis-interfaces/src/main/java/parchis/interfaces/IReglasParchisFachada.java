package parchis.interfaces;

import parchis.dtos.EstadoJuegoDTO;
import parchis.dtos.PerfilDTO;

/**
 * Fachada del subsistema Reglas: CU-03 Lanzar dado y mover ficha, CU-04 Abandonar partida
 * y CU-05 Terminar partida y registrar estadisticas.
 * Cada operacion actua sobre el jugador de esta computadora (una computadora por jugador).
 */
public interface IReglasParchisFachada {

    int FICHAS_POR_JUGADOR = 4;
    int TOTAL_CASILLAS = 68;

    /** CU-03. Lanza el dado del jugador local. */
    EstadoJuegoDTO lanzarDado() throws ReglasParchisException;

    /** CU-03. Mueve la ficha indicada (0 a 3) del jugador local con el dado o con un premio. */
    EstadoJuegoDTO moverFicha(int numeroFicha) throws ReglasParchisException;

    /** CU-04. El jugador local abandona; se registra como partida jugada y no ganada. */
    EstadoJuegoDTO abandonarPartida() throws ReglasParchisException;

    EstadoJuegoDTO obtenerEstado();

    /** CU-05. Estadisticas del jugador local guardadas en MySQL despues de terminar. */
    PerfilDTO obtenerEstadisticas() throws ReglasParchisException;

    void agregarObservador(ObservadorReglas observador);
}
