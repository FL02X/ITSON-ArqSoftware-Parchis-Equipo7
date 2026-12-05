package parchis.presentacion;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JTextField;
import java.awt.Color;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.concurrent.Callable;

/** Storyboard 4 (CU-01): ingresar codigo de sala. */
class UnirseSalaView extends Tarjeta {

    private static final long serialVersionUID = 1L;
    private final JTextField codigo = Estilo.campo();
    private final JLabel error = Estilo.etiqueta(" ", Estilo.NORMAL);
    private final JButton confirmar = Estilo.boton("Confirmar");

    UnirseSalaView(final VentanaPrincipal ventana, final ControlSala control) {
        agregar(Estilo.etiqueta("Ingresar codigo de sala", Estilo.TITULO), 0);
        agregar(codigo, 12);
        agregar(confirmar, 24);
        JButton regresar = Estilo.boton("Regresar");
        agregar(regresar, 10);
        error.setForeground(new Color(0xB00020));
        agregar(error, 10);
        ActionListener accion = new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                final String c = codigo.getText().trim();
                if (c.isEmpty()) {
                    error.setText("Escribe el codigo que te dio quien creo la sala.");
                    return;
                }
                confirmar.setEnabled(false);
                error.setText("Buscando la sala " + c + "...");
                Tarea.ejecutar(new Callable<Object>() {
                    @Override
                    public Object call() throws Exception {
                        return control.unirse(c);
                    }
                }, new Tarea.AlTerminar<Object>() {
                    @Override
                    public void listo(Object r) {
                        confirmar.setEnabled(true);
                        error.setText(" ");
                        ventana.mostrarSala();
                    }
                }, new Tarea.AlFallar() {
                    @Override
                    public void error(Throwable causa) {
                        confirmar.setEnabled(true);
                        error.setText("<html><div style='width:320px;text-align:center'>" + causa.getMessage()
                                + "</div></html>");
                    }
                });
            }
        };
        confirmar.addActionListener(accion);
        codigo.addActionListener(accion);
        regresar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                ventana.mostrarMenuSala();
            }
        });
    }
}
