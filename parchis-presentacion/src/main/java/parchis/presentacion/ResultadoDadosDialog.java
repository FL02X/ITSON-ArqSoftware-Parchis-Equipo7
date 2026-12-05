package parchis.presentacion;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import java.awt.Component;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Window;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/** Storyboard 7 (CU-03): "TU RESULTADO FUE 7 Y 2" y Confirmar. */
class ResultadoDadosDialog extends JDialog {

    private static final long serialVersionUID = 1L;

    ResultadoDadosDialog(Component padre, int dado1, int dado2, String detalle) {
        super((Window) SwingUtilities.getWindowAncestor(padre), "Resultado de los dados", ModalityType.APPLICATION_MODAL);
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(Estilo.PANEL);
        p.setBorder(BorderFactory.createEmptyBorder(30, 50, 30, 50));
        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0;
        g.insets = new Insets(8, 0, 8, 0);
        p.add(new JLabel(new IconoDados(dado1, dado2, 64)), g);
        p.add(Estilo.etiqueta("TU RESULTADO FUE", Estilo.TITULO), g);
        JTextField resultado = Estilo.campo();
        resultado.setText(dado1 + " Y " + dado2);
        resultado.setEditable(false);
        resultado.setHorizontalAlignment(SwingConstants.CENTER);
        p.add(resultado, g);
        JLabel texto = Estilo.etiqueta("<html><div style='width:260px;text-align:center'>" + detalle + "</div></html>",
                Estilo.NORMAL);
        texto.setForeground(Estilo.TEXTO_SUAVE);
        p.add(texto, g);
        JButton confirmar = Estilo.boton("Confirmar");
        p.add(confirmar, g);
        confirmar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dispose();
            }
        });
        setContentPane(p);
        pack();
        setLocationRelativeTo(padre);
    }
}
