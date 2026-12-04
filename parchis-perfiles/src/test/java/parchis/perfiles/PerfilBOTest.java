package parchis.perfiles;

import org.junit.Test;
import parchis.datos.PerfilDAOMemoria;
import parchis.dtos.PerfilDTO;

import static org.junit.Assert.assertEquals;

/** Prueba PerfilBO con el DAO en memoria: no necesita MySQL (ejercicio 7). */
public class PerfilBOTest {

    @Test
    public void creaElPerfilLaPrimeraVezYLoCargaLaSegunda() throws Exception {
        PerfilBO bo = new PerfilBO(new PerfilDAOMemoria());
        PerfilDTO nuevo = bo.obtenerOCrear("Ana", "Rojo", "gato");
        assertEquals(0, nuevo.getPartidasJugadas());
        PerfilDTO otraVez = bo.obtenerOCrear("Ana", "Azul", "perro");
        assertEquals("Rojo", otraVez.getColorPreferido());
    }

    @Test
    public void registrarPartidaSumaJugadasYGanadas() throws Exception {
        PerfilBO bo = new PerfilBO(new PerfilDAOMemoria());
        bo.obtenerOCrear("Beto", "Azul", "perro");
        bo.registrarPartida("Beto", true);
        PerfilDTO p = bo.registrarPartida("Beto", false);
        assertEquals(2, p.getPartidasJugadas());
        assertEquals(1, p.getPartidasGanadas());
    }
}
