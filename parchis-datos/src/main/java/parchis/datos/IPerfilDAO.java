package parchis.datos;

/**
 * Acceso a la tabla perfil. PerfilBO solo conoce esta interfaz.
 */
public interface IPerfilDAO {

    /** El perfil con ese nombre, o null si no existe en esta computadora. */
    PerfilEntidad buscar(String nombre) throws PersistenciaException;

    /** Guarda un perfil nuevo (CU-01). */
    void guardar(PerfilEntidad perfil) throws PersistenciaException;

    /** CU-05: suma una partida jugada y, si gano, una ganada. */
    void registrarPartida(String nombre, boolean gano) throws PersistenciaException;
}
