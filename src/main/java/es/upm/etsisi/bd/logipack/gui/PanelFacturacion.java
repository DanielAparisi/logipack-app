package es.upm.etsisi.bd.logipack.gui;

import es.upm.etsisi.bd.logipack.dao.LogiPackDAO;
import es.upm.etsisi.bd.logipack.modelo.Cliente;
import es.upm.etsisi.bd.logipack.modelo.ResumenFactura;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.SpinnerNumberModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;

/**
 * Pestaña de facturación: facturas de cada empresa y generación de la factura mensual.
 */
class PanelFacturacion extends JPanel {

    private final LogiPackDAO dao;

    private final JComboBox<Cliente> comboEmpresa = new JComboBox<>();
    private final JSpinner spinnerMes = new JSpinner(new SpinnerNumberModel(9, 1, 12, 1));
    private final JSpinner spinnerAnio = new JSpinner(new SpinnerNumberModel(2026, 2020, 2100, 1));
    private final ModeloTabla<ResumenFactura> modelo = new ModeloTabla<>(
            f -> new Object[]{f.numero(), f.fechaExpedicion(), f.estado(), f.numEnvios(), f.numBultos(),
                    f.importeBruto(), f.descuentoPct() + " %", f.baseImponible(), f.iva(), f.total()},
            "Número", "Fecha", "Estado", "Envíos", "Bultos", "Bruto (€)", "Descuento", "Base (€)", "IVA (€)", "Total (€)");

    PanelFacturacion(LogiPackDAO dao) {
        super(new BorderLayout(5, 5));
        this.dao = dao;
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        try {
            dao.listarClientes().stream().filter(Cliente::esEmpresa).forEach(comboEmpresa::addItem);
        } catch (Exception e) {
            Dialogos.errorAlCargar(this, e);
        }
        comboEmpresa.addActionListener(e -> actualizar());

        JPanel norte = new JPanel(new FlowLayout(FlowLayout.LEFT));
        norte.add(new JLabel("Empresa:"));
        norte.add(comboEmpresa);
        add(norte, BorderLayout.NORTH);

        add(new JScrollPane(new JTable(modelo)), BorderLayout.CENTER);

        spinnerAnio.setEditor(new JSpinner.NumberEditor(spinnerAnio, "#"));
        JButton botonGenerar = new JButton("Generar factura del mes");
        botonGenerar.addActionListener(e -> generar());
        JPanel sur = new JPanel(new FlowLayout(FlowLayout.LEFT));
        sur.setBorder(BorderFactory.createTitledBorder("Facturación mensual"));
        sur.add(new JLabel("Mes:"));
        sur.add(spinnerMes);
        sur.add(new JLabel("Año:"));
        sur.add(spinnerAnio);
        sur.add(botonGenerar);
        add(sur, BorderLayout.SOUTH);

        actualizar(true);
    }

    private void actualizar() {
        actualizar(false);
    }

    private void actualizar(boolean inicial) {
        Cliente empresa = (Cliente) comboEmpresa.getSelectedItem();
        if (empresa == null) {
            return;
        }
        try {
            modelo.setFilas(dao.facturasEmpresa(empresa.nif()));
        } catch (Exception e) {
            if (inicial) {
                Dialogos.errorAlCargar(this, e);
            } else {
                Dialogos.error(this, e);
            }
        }
    }

    private void generar() {
        Cliente empresa = (Cliente) comboEmpresa.getSelectedItem();
        if (empresa == null) {
            return;
        }
        int mes = (Integer) spinnerMes.getValue();
        int anio = (Integer) spinnerAnio.getValue();
        try {
            Integer numero = dao.generarFactura(empresa.nif(), mes, anio);
            if (numero == null) {
                Dialogos.info(this, "La empresa no tiene nada que facturar en " + mes + "/" + anio + ".");
            } else {
                Dialogos.info(this, "Creada la factura número " + numero + ".");
            }
            actualizar();
        } catch (Exception e) {
            Dialogos.error(this, e);
        }
    }
}
