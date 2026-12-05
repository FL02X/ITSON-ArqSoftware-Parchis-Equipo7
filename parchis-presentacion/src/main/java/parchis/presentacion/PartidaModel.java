package parchis.presentacion;

import parchis.dtos.EstadoJuegoDTO;
import parchis.interfaces.ObservadorReglas;

import javax.swing.SwingUtilities;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/** Modelo de la partida (MVC). Recibe cada cambio de Reglas, propio o de otra computadora. */
class PartidaModel implements ObservadorReglas {

    /** Una vista que se repinta cuando cambia la partida. */
    interface Vista {
        void mostrar(EstadoJuegoDTO estado);
    }

    private final List<Vista> vistas = new CopyOnWriteArrayList<Vista>();
    private volatile EstadoJuegoDTO estado;

    void agregarVista(Vista v) {
        vistas.add(v);
    }

    EstadoJuegoDTO getEstado() {
        return estado;
    }

    @Override
    public void juegoActualizado(final EstadoJuegoDTO nuevo) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                estado = nuevo;
                for (Vista v : vistas) {
                    v.mostrar(nuevo);
                }
            }
        });
    }
}
