package parchis.presentacion;

import javax.swing.SwingWorker;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;

/** Corre una operacion de red fuera del hilo de Swing para que la ventana no se congele. */
final class Tarea {

    interface AlTerminar<T> {
        void listo(T resultado);
    }

    interface AlFallar {
        void error(Throwable causa);
    }

    private Tarea() {
    }

    static <T> void ejecutar(final Callable<T> trabajo, final AlTerminar<T> ok, final AlFallar error) {
        new SwingWorker<T, Void>() {
            @Override
            protected T doInBackground() throws Exception {
                return trabajo.call();
            }

            @Override
            protected void done() {
                try {
                    ok.listo(get());
                } catch (ExecutionException ex) {
                    error.error(ex.getCause());
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                }
            }
        }.execute();
    }
}
