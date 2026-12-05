package parchis.presentacion;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JTextField;
import java.awt.Color;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/** Storyboard 1 (CU-01): ingresar nombre de usuario. */
class NombreView extends Tarjeta {

    private static final long serialVersionUID = 1L;
    private final JTextField nombre = Estilo.campo();
    private final JLabel error = Estilo.etiqueta(" ", Estilo.NORMAL);

    NombreView(final VentanaPrincipal ventana, final ControlSala control) {
        agregar(Estilo.etiqueta("Ingresar nombre de usuario", Estilo.TITULO), 0);
        agregar(nombre, 12);
        JButton confirmar = Estilo.boton("Confirmar");
        agregar(confirmar, 22);
        error.setForeground(new Color(0xB00020));
        agregar(error, 12);
        ActionListener accion = new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String n = nombre.getText().trim();
                if (!n.matches("[\\p{L}0-9 ]{3,20}")) {
                    error.setText("El nombre debe tener de 3 a 20 letras o numeros.");
                    return;
                }
                error.setText(" ");
                control.setNombre(n);
                ventana.mostrarMenuSala();
            }
        };
        confirmar.addActionListener(accion);
        nombre.addActionListener(accion);
    }
}
