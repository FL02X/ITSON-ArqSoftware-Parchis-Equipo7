package parchis.datos;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Implementacion en memoria de IPerfilDAO para pruebas sin MySQL (ejercicio 7).
 * Mismo contrato que PerfilDAOMySQL: se puede sustituir sin cambiar PerfilBO.
 */
public class PerfilDAOMemoria implements IPerfilDAO {

    private final Map<String, PerfilEntidad> perfiles = new LinkedHashMap<String, PerfilEntidad>();

    @Override
    public synchronized PerfilEntidad buscar(String nombre) {
        return perfiles.get(nombre);
    }

    @Override
    public synchronized void guardar(PerfilEntidad perfil) throws PersistenciaException {
        if (perfiles.containsKey(perfil.getNombre())) {
            throw new PersistenciaException("Ya existe el perfil " + perfil.getNombre(), null);
        }
        perfiles.put(perfil.getNombre(), perfil);
    }

    @Override
    public synchronized void registrarPartida(String nombre, boolean gano) throws PersistenciaException {
        PerfilEntidad p = perfiles.get(nombre);
        if (p == null) {
            throw new PersistenciaException("No existe el perfil " + nombre, null);
        }
        perfiles.put(nombre, new PerfilEntidad(p.getNombre(), p.getColorPreferido(), p.getAvatar(),
                p.getPartidasJugadas() + 1, p.getPartidasGanadas() + (gano ? 1 : 0)));
    }
}
