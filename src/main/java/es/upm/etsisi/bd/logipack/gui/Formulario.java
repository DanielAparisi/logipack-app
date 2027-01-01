package es.upm.etsisi.bd.logipack.gui;

import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

/**
 * Panel con pares etiqueta-campo dispuestos en filas.
 */
class Formulario extends JPanel {

    private int fila = 0;

    Formulario() {
        super(new GridBagLayout());
    }

    Formulario campo(String etiqueta, JComponent componente) {
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(3, 4, 3, 4);
        c.gridy = fila++;
        c.gridx = 0;
        c.anchor = GridBagConstraints.LINE_END;
        add(new JLabel(etiqueta), c);
        c.gridx = 1;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.anchor = GridBagConstraints.LINE_START;
        add(componente, c);
        return this;
    }
}
