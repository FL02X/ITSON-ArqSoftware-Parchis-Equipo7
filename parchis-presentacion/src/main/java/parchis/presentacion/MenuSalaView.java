package parchis.presentacion;

import javax.swing.JButton;
import javax.swing.JPanel;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/** Storyboard 2 (CU-01): unirse a una sala o crear una. */
class MenuSalaView extends Tarjeta {

    private static final long serialVersionUID = 1L;

    MenuSalaView(final VentanaPrincipal ventana) {
        JPanel botones = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 0));
        botones.setBackground(Estilo.PANEL);
        JButton unirse = Estilo.botonGrande("UNIRSE A SALA");
        JButton crear = Estilo.botonGrande("CREAR SALA");
        botones.add(unirse);
        botones.add(crear);
        agregar(botones, 0);
        JButton regresar = Estilo.boton("Regresar");
        agregar(regresar, 28);
        unirse.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                ventana.mostrarUnirse();
            }
        });
        crear.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                ventana.mostrarCrear();
            }
        });
        regresar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                ventana.mostrarNombre();
            }
        });
    }
}
