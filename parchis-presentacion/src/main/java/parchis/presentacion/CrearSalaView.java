package parchis.presentacion;

import parchis.interfaces.IFachadaSala;

import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/** Storyboard 3 (CU-01): codigo de sala, numero de jugadores y CREAR SALA. */
class CrearSalaView extends Tarjeta {

    private static final long serialVersionUID = 1L;
    private final JLabel codigo = Estilo.etiqueta("", Estilo.GRANDE);
    private final JRadioButton[] opciones = new JRadioButton[3];
    private final JLabel error = Estilo.etiqueta(" ", Estilo.NORMAL);
    private final JButton crear = Estilo.boton("CREAR SALA");

    CrearSalaView(final VentanaPrincipal ventana, final ControlSala control) {
        agregar(Estilo.etiqueta("CODIGO DE SALA", Estilo.TITULO), 0);
        agregar(codigo, 14);
        agregar(Estilo.etiqueta("Numero de jugadores", Estilo.TITULO), 26);
        JPanel radios = new JPanel(new FlowLayout(FlowLayout.CENTER, 14, 0));
        radios.setBackground(Estilo.PANEL);
        ButtonGroup grupo = new ButtonGroup();
        for (int i = 0; i < opciones.length; i++) {
            int n = IFachadaSala.MINIMO_JUGADORES + i;
            opciones[i] = new JRadioButton(String.valueOf(n));
            opciones[i].setFont(Estilo.TITULO);
            opciones[i].setBackground(Estilo.PANEL);
            grupo.add(opciones[i]);
            radios.add(opciones[i]);
        }
        opciones[opciones.length - 1].setSelected(true);
        agregar(radios, 10);
        agregar(crear, 22);
        JButton regresar = Estilo.boton("Regresar");
        agregar(regresar, 10);
        error.setForeground(new Color(0xB00020));
        agregar(error, 10);

        crear.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                final int jugadores = seleccion();
                final String c = codigo.getText();
                crear.setEnabled(false);
                error.setText("Creando la sala...");
                Tarea.ejecutar(new java.util.concurrent.Callable<Object>() {
                    @Override
                    public Object call() throws Exception {
                        return control.crearSala(jugadores, c);
                    }
                }, new Tarea.AlTerminar<Object>() {
                    @Override
                    public void listo(Object r) {
                        crear.setEnabled(true);
                        error.setText(" ");
                        ventana.mostrarSala();
                    }
                }, new Tarea.AlFallar() {
                    @Override
                    public void error(Throwable causa) {
                        crear.setEnabled(true);
                        error.setText(causa.getMessage());
                    }
                });
            }
        });
        regresar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                ventana.mostrarMenuSala();
            }
        });
    }

    /** Cada vez que se muestra se genera un codigo nuevo. */
    void preparar(ControlSala control) {
        codigo.setText(control.nuevoCodigo());
        error.setText(" ");
    }

    private int seleccion() {
        for (int i = 0; i < opciones.length; i++) {
            if (opciones[i].isSelected()) {
                return IFachadaSala.MINIMO_JUGADORES + i;
            }
        }
        return IFachadaSala.MAXIMO_JUGADORES;
    }
}
