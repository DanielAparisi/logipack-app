package es.upm.etsisi.bd.logipack.gui;

import es.upm.etsisi.bd.logipack.dao.LogiPackDAO;
import es.upm.etsisi.bd.logipack.modelo.OcupacionCentro;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import java.awt.BorderLayout;
import java.awt.FlowLayout;

/**
 * Pestaña de centros de distribución: ocupación volumétrica actual de cada centro.
 */
class PanelCentros extends JPanel {

    private final LogiPackDAO dao;

    private final ModeloTabla<OcupacionCentro> modelo = new ModeloTabla<>(
            c -> new Object[]{c.codigo(), c.nombre(), c.provincia(), c.capacidad(), c.numBultos(),
                    c.volumenOcupado(), c.porcentaje()},
            "Código", "Nombre", "Provincia", "Capacidad (m³)", "Bultos", "Volumen ocupado (m³)", "% ocupación");

    PanelCentros(LogiPackDAO dao) {
        super(new BorderLayout(5, 5));
        this.dao = dao;
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        add(new JScrollPane(new JTable(modelo)), BorderLayout.CENTER);
        JButton botonActualizar = new JButton("Actualizar");
        botonActualizar.addActionListener(e -> actualizar());
        JPanel sur = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        sur.add(botonActualizar);
        add(sur, BorderLayout.SOUTH);

        actualizar(true);
    }

    private void actualizar() {
        actualizar(false);
    }

    private void actualizar(boolean inicial) {
        try {
            modelo.setFilas(dao.ocupacionCentros());
        } catch (Exception e) {
            if (inicial) {
                Dialogos.errorAlCargar(this, e);
            } else {
                Dialogos.error(this, e);
            }
        }
    }
}
