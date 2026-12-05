package parchis.presentacion;

import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JPanel;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

/** Panel blanco centrado sobre el fondo gris, como cada cuadro del storyboard. */
class Tarjeta extends JPanel {

    private static final long serialVersionUID = 1L;
    private final JPanel contenido = new JPanel(new GridBagLayout());
    private int fila;

    Tarjeta() {
        super(new GridBagLayout());
        setBackground(Estilo.FONDO);
        contenido.setBackground(Estilo.PANEL);
        contenido.setBorder(BorderFactory.createEmptyBorder(30, 50, 30, 50));
        add(contenido);
    }

    /** Agrega un renglon centrado con espacio arriba. */
    void agregar(JComponent c, int espacioArriba) {
        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0;
        g.gridy = fila++;
        g.insets = new Insets(espacioArriba, 0, 0, 0);
        g.anchor = GridBagConstraints.CENTER;
        contenido.add(c, g);
    }

    JPanel getContenido() {
        return contenido;
    }
}
