package parchis.perfiles;

import parchis.datos.IPerfilDAO;
import parchis.datos.PerfilEntidad;
import parchis.datos.PersistenciaException;
import parchis.dtos.PerfilDTO;

/**
 * Objeto de negocio del perfil. Recibe el DAO por su interfaz (en pruebas se le pasa
 * PerfilDAOMemoria), convierte entidades a DTOs y traduce errores tecnicos a NegocioException.
 */
public class PerfilBO {

    private final IPerfilDAO dao;

    public PerfilBO(IPerfilDAO dao) {
        this.dao = dao;
    }

    /** CU-01: si el nombre ya existe en esta computadora se carga su perfil; si no, se crea. */
    public PerfilDTO obtenerOCrear(String nombre, String color, String avatar) throws NegocioException {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new NegocioException("El perfil necesita un nombre.", null);
        }
        try {
            PerfilEntidad guardado = dao.buscar(nombre.trim());
            if (guardado != null) {
                return convertir(guardado);
            }
            PerfilEntidad nuevo = new PerfilEntidad(nombre.trim(), color, avatar, 0, 0);
            dao.guardar(nuevo);
            return convertir(nuevo);
        } catch (PersistenciaException e) {
            throw new NegocioException("No se pudo cargar ni guardar el perfil de " + nombre + ".", e);
        }
    }

    /** CU-04 y CU-05: suma la partida al perfil y regresa las estadisticas actualizadas. */
    public PerfilDTO registrarPartida(String nombre, boolean gano) throws NegocioException {
        try {
            dao.registrarPartida(nombre, gano);
            PerfilEntidad e = dao.buscar(nombre);
            if (e == null) {
                throw new NegocioException("No existe el perfil de " + nombre + ".", null);
            }
            return convertir(e);
        } catch (PersistenciaException e) {
            throw new NegocioException("No se pudieron guardar las estadisticas de " + nombre + ".", e);
        }
    }

    /** CU-05: estadisticas guardadas del jugador, o null si no tiene perfil. */
    public PerfilDTO consultar(String nombre) throws NegocioException {
        try {
            PerfilEntidad e = dao.buscar(nombre);
            return e == null ? null : convertir(e);
        } catch (PersistenciaException e) {
            throw new NegocioException("No se pudo consultar el perfil de " + nombre + ".", e);
        }
    }

    private static PerfilDTO convertir(PerfilEntidad e) {
        return new PerfilDTO(e.getNombre(), e.getColorPreferido(), e.getAvatar(), e.getPartidasJugadas(),
                e.getPartidasGanadas());
    }
}
