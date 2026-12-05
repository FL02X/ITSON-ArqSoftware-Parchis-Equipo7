package parchis.presentacion;

import parchis.dtos.SalaDTO;
import parchis.interfaces.ObservadorSala;

import javax.swing.SwingUtilities;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/** Modelo de la sala (MVC). Recibe los cambios de la fachada y avisa a las vistas en el hilo de Swing. */
class SalaModel implements ObservadorSala {

    /** Una vista que se repinta cuando cambia la sala. */
    interface Vista {
        void mostrar(SalaDTO sala);
    }

    private final List<Vista> vistas = new CopyOnWriteArrayList<Vista>();
    private volatile SalaDTO sala;

    void agregarVista(Vista v) {
        vistas.add(v);
    }

    SalaDTO getSala() {
        return sala;
    }

    @Override
    public void salaActualizada(final SalaDTO nueva) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                sala = nueva;
                for (Vista v : vistas) {
                    v.mostrar(nueva);
                }
            }
        });
    }
}
