package parchis.interfaces;

import parchis.dtos.JugadorDTO;

import java.util.List;

/**
 * Puerto entre subsistemas: Sala le entrega a Reglas los jugadores al iniciar la partida (CU-02).
 * Sala solo conoce esta interfaz, no la clase concreta de Reglas.
 */
public interface IInicioPartida {

    void iniciar(List<JugadorDTO> jugadores);
}
