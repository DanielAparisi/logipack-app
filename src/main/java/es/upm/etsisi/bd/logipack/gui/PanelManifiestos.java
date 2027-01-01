package es.upm.etsisi.bd.logipack.gui;

import es.upm.etsisi.bd.logipack.dao.LogiPackDAO;
import es.upm.etsisi.bd.logipack.modelo.CargaManifiesto;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Arrays;
import java.util.List;

/**
 * Pestaña de manifiestos: ver la carga de cada manifiesto y cargar nuevos bultos en él.
 */
class PanelManifiestos extends JPanel {

    private final LogiPackDAO dao;

    private final ModeloTabla<CargaManifiesto> modelo = new ModeloTabla<>(
            m -> new Object[]{m.id(), m.fecha(), m.franja(), m.centroOrigen(), m.centroDestino(), m.matricula(),
                    m.numBultos(), m.pesoTotal() + " / " + m.mma(), porcentaje(m.pesoTotal(), m.mma()),
                    m.volumenTotal() + " / " + m.volumenVehiculo(), porcentaje(m.volumenTotal(), m.volumenVehiculo())},
            "Id", "Fecha", "Franja", "Origen", "Destino", "Vehículo", "Bultos",
            "Peso (kg)", "% peso", "Volumen (m³)", "% volumen");
    private final JTable tabla = new JTable(modelo);
    private final JTextField campoCodigos = new JTextField(40);

    PanelManifiestos(LogiPackDAO dao) {
        super(new BorderLayout(5, 5));
        this.dao = dao;
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        add(new JScrollPane(tabla), BorderLayout.CENTER);

        JButton botonActualizar = new JButton("Actualizar");
        JButton botonCargar = new JButton("Cargar en el manifiesto seleccionado");
        botonActualizar.addActionListener(e -> actualizar());
        botonCargar.addActionListener(e -> cargar());

        JPanel sur = new JPanel(new FlowLayout(FlowLayout.LEFT));
        sur.setBorder(BorderFactory.createTitledBorder("Cargar bultos (todos o ninguno)"));
        sur.add(new JLabel("Códigos separados por comas:"));
        sur.add(campoCodigos);
        sur.add(botonCargar);
        sur.add(botonActualizar);
        add(sur, BorderLayout.SOUTH);

        actualizar(true);
    }

    private static String porcentaje(BigDecimal parte, BigDecimal total) {
        if (parte == null || total == null || total.signum() == 0) {
            return "";
        }
        return parte.multiply(BigDecimal.valueOf(100)).divide(total, 2, RoundingMode.HALF_UP) + " %";
    }

    private void actualizar() {
        actualizar(false);
    }

    private void actualizar(boolean inicial) {
        try {
            modelo.setFilas(dao.listarManifiestos());
        } catch (Exception e) {
            if (inicial) {
                Dialogos.errorAlCargar(this, e);
            } else {
                Dialogos.error(this, e);
            }
        }
    }

    private void cargar() {
        int fila = tabla.getSelectedRow();
        if (fila < 0) {
            Dialogos.error(this, "Seleccionad un manifiesto.");
            return;
        }
        List<String> codigos = Arrays.stream(campoCodigos.getText().split(","))
                .map(String::strip)
                .filter(s -> !s.isEmpty())
                .toList();
        if (codigos.isEmpty()) {
            Dialogos.error(this, "Escribid al menos un código de seguimiento.");
            return;
        }
        int id = modelo.getFila(tabla.convertRowIndexToModel(fila)).id();
        try {
            dao.cargarBultosEnManifiesto(id, codigos);
            Dialogos.info(this, codigos.size() + " bulto(s) cargado(s) en el manifiesto " + id + ".");
            campoCodigos.setText("");
            actualizar();
        } catch (Exception e) {
            Dialogos.error(this, e);
        }
    }
}
