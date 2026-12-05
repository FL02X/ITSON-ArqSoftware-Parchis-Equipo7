package parchis.presentacion;

import parchis.dtos.SalaDTO;
import parchis.fabrica.FabricaParchis;
import parchis.interfaces.IFachadaSala;
import parchis.interfaces.IReglasParchisFachada;
import parchis.interfaces.SalaException;

import java.io.IOException;

/**
 * Controlador de CU-01 Registrarse y unirse a la sala y CU-02 Iniciar partida.
 * Obtiene las fachadas de la fabrica: nunca crea una clase concreta.
 */
class ControlSala {

    private final SalaModel salaModel;
    private final PartidaModel partidaModel;
    private String nombre;
    private IFachadaSala sala;

    ControlSala(SalaModel salaModel, PartidaModel partidaModel) {
        this.salaModel = salaModel;
        this.partidaModel = partidaModel;
    }

    void setNombre(String nombre) {
        this.nombre = nombre == null ? "" : nombre.trim();
    }

    String getNombre() {
        return nombre;
    }

    String nuevoCodigo() {
        return FabricaParchis.nuevoCodigo();
    }

    /** CU-01 (crear): abre la sala en esta computadora y registra al anfitrion. */
    SalaDTO crearSala(int jugadores, String codigo) throws IOException, SalaException {
        FabricaParchis.crearSala(nombre, jugadores, codigo);
        return registrar();
    }

    /** CU-01 (unirse): encuentra la sala por su codigo y registra al jugador. */
    SalaDTO unirse(String codigo) throws IOException, SalaException {
        FabricaParchis.unirseASala(nombre, codigo);
        return registrar();
    }

    /** CU-02. */
    void iniciarPartida() throws SalaException {
        sala.iniciarPartida();
    }

    void cancelar() {
        FabricaParchis.reiniciar();
        sala = null;
    }

    private SalaDTO registrar() throws SalaException {
        sala = FabricaParchis.obtenerFachadaSala();
        IReglasParchisFachada reglas = FabricaParchis.obtenerFachadaReglas();
        sala.agregarObservador(salaModel);
        reglas.agregarObservador(partidaModel);
        try {
            return sala.registrarJugador(nombre, null, null);
        } catch (SalaException ex) {
            cancelar();
            throw ex;
        }
    }
}
