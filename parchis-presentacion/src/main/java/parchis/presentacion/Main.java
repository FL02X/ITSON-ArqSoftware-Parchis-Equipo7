package parchis.presentacion;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * Arranca el Parchis en red. Una ventana por computadora (un jugador por computadora).
 * Para probar en una sola computadora se pueden abrir varias ventanas: cada una toma un puerto libre.
 * Con -Dparchis.modoPrueba=true la ventana deja elegir los dados (solo para los casos de prueba).
 */
public class Main {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                try {
                    UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
                } catch (Exception ignorada) {
                    // se queda el aspecto por defecto
                }
                new VentanaPrincipal().setVisible(true);
            }
        });
    }
}
