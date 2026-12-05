package parchis.presentacion;

import parchis.dtos.EstadoJuegoDTO;
import parchis.dtos.PerfilDTO;
import parchis.fabrica.FabricaParchis;
import parchis.interfaces.IReglasParchisFachada;
import parchis.interfaces.ReglasParchisException;

/** Controlador de CU-03 Lanzar dados y mover ficha, CU-04 Abandonar y CU-05 Terminar partida. */
class ControlPartida {

    private IReglasParchisFachada reglas() {
        return FabricaParchis.obtenerFachadaReglas();
    }

    EstadoJuegoDTO lanzarDados() throws ReglasParchisException {
        return reglas().lanzarDado();
    }

    EstadoJuegoDTO moverFicha(int numero) throws ReglasParchisException {
        return reglas().moverFicha(numero);
    }

    EstadoJuegoDTO abandonar() throws ReglasParchisException {
        return reglas().abandonarPartida();
    }

    PerfilDTO estadisticas() throws ReglasParchisException {
        return reglas().obtenerEstadisticas();
    }

    boolean modoPrueba() {
        return FabricaParchis.modoPrueba();
    }

    void forzarDados(int dado1, int dado2) {
        FabricaParchis.forzarDados(dado1, dado2);
    }

    void salir() {
        FabricaParchis.reiniciar();
    }
}
