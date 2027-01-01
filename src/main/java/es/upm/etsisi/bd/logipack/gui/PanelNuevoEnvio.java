package es.upm.etsisi.bd.logipack.gui;

import es.upm.etsisi.bd.logipack.dao.LogiPackDAO;
import es.upm.etsisi.bd.logipack.modelo.Cliente;
import es.upm.etsisi.bd.logipack.modelo.EnvioCreado;
import es.upm.etsisi.bd.logipack.modelo.NuevoBulto;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.math.BigDecimal;

/**
 * Pestaña de alta de envíos: se eligen el cliente y los bultos y se crea el envío completo en una transacción.
 */
class PanelNuevoEnvio extends JPanel {

    private final LogiPackDAO dao;

    private final JComboBox<Cliente> comboCliente = new JComboBox<>();
    private final JTextField campoPeso = new JTextField("2.5", 6);
    private final JTextField campoAlto = new JTextField("20", 6);
    private final JTextField campoAncho = new JTextField("30", 6);
    private final JTextField campoLargo = new JTextField("40", 6);
    private final JTextField campoValor = new JTextField("50", 6);
    private final JCheckBox checkUrgente = new JCheckBox("Urgente");
    private final JCheckBox checkFragil = new JCheckBox("Frágil");
    private final JCheckBox checkRefrigerado = new JCheckBox("Refrigerado");
    private final JCheckBox checkSeguro = new JCheckBox("Seguro");
    private final JComboBox<String> comboDestino = new JComboBox<>();
    private final JLabel etiquetaCoste = new JLabel(" ");

    private final ModeloTabla<NuevoBulto> modeloBultos = new ModeloTabla<>(
            b -> new Object[]{b.peso(), b.alto() + " x " + b.ancho() + " x " + b.largo(), b.valorDeclarado(),
                    b.urgente() ? "sí" : "no", b.fragil() ? "sí" : "no", b.seguro() ? "sí" : "no", b.direccionDestino()},
            "Peso (kg)", "Medidas (cm)", "Valor (€)", "Urgente", "Frágil", "Seguro", "Destino");

    PanelNuevoEnvio(LogiPackDAO dao) {
        super(new BorderLayout(5, 5));
        this.dao = dao;
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        comboDestino.setEditable(true);
        try {
            dao.listarClientes().forEach(comboCliente::addItem);
        } catch (Exception e) {
            Dialogos.errorAlCargar(this, e);
        }
        try {
            dao.listarDestinos().forEach(comboDestino::addItem);
        } catch (Exception e) {
            Dialogos.errorAlCargar(this, e);
        }

        JPanel cabecera = new JPanel(new FlowLayout(FlowLayout.LEFT));
        cabecera.add(new JLabel("Cliente:"));
        cabecera.add(comboCliente);
        add(cabecera, BorderLayout.NORTH);

        JScrollPane scroll = new JScrollPane(new JTable(modeloBultos));
        scroll.setBorder(BorderFactory.createTitledBorder("Bultos del envío"));
        add(scroll, BorderLayout.CENTER);

        // Formulario de un bulto
        JPanel medidas = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        medidas.add(new JLabel("alto"));
        medidas.add(campoAlto);
        medidas.add(new JLabel("ancho"));
        medidas.add(campoAncho);
        medidas.add(new JLabel("largo"));
        medidas.add(campoLargo);
        JPanel opciones = new JPanel(new GridLayout(1, 4));
        opciones.add(checkUrgente);
        opciones.add(checkFragil);
        opciones.add(checkRefrigerado);
        opciones.add(checkSeguro);
        Formulario formulario = new Formulario()
                .campo("Peso (kg):", campoPeso)
                .campo("Medidas (cm):", medidas)
                .campo("Valor declarado (€):", campoValor)
                .campo("Opciones:", opciones)
                .campo("Destino:", comboDestino)
                .campo("Coste:", etiquetaCoste);

        JButton botonCoste = new JButton("Calcular coste");
        JButton botonAnadir = new JButton("Añadir bulto");
        JButton botonQuitar = new JButton("Quitar bulto");
        JButton botonCrear = new JButton("Crear envío");
        botonCoste.addActionListener(e -> calcularCoste());
        botonAnadir.addActionListener(e -> anadirBulto());
        botonQuitar.addActionListener(e -> quitarBulto(scroll));
        botonCrear.addActionListener(e -> crearEnvio());

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        botones.add(botonCoste);
        botones.add(botonAnadir);
        botones.add(botonQuitar);
        botones.add(botonCrear);

        JPanel sur = new JPanel(new BorderLayout());
        sur.setBorder(BorderFactory.createTitledBorder("Datos del bulto"));
        sur.add(formulario, BorderLayout.CENTER);
        sur.add(botones, BorderLayout.SOUTH);
        add(sur, BorderLayout.SOUTH);
    }

    private NuevoBulto leerBulto() {
        String valor = campoValor.getText().strip();
        Object destino = comboDestino.getSelectedItem();
        return new NuevoBulto(
                new BigDecimal(campoPeso.getText().strip()),
                new BigDecimal(campoAlto.getText().strip()),
                new BigDecimal(campoAncho.getText().strip()),
                new BigDecimal(campoLargo.getText().strip()),
                checkUrgente.isSelected(),
                checkFragil.isSelected(),
                checkRefrigerado.isSelected(),
                checkSeguro.isSelected(),
                valor.isEmpty() ? null : new BigDecimal(valor),
                destino == null ? "" : destino.toString().strip());
    }

    private void calcularCoste() {
        try {
            etiquetaCoste.setText(dao.calcularCoste(leerBulto()) + " €");
        } catch (NumberFormatException e) {
            Dialogos.error(this, "Revisad los números del formulario.");
        } catch (Exception e) {
            Dialogos.error(this, e);
        }
    }

    private void anadirBulto() {
        try {
            modeloBultos.anadir(leerBulto());
        } catch (NumberFormatException e) {
            Dialogos.error(this, "Revisad los números del formulario.");
        }
    }

    private void quitarBulto(JScrollPane scroll) {
        JTable tabla = (JTable) scroll.getViewport().getView();
        int fila = tabla.getSelectedRow();
        if (fila >= 0) {
            modeloBultos.quitar(fila);
        }
    }

    private void crearEnvio() {
        Cliente cliente = (Cliente) comboCliente.getSelectedItem();
        if (cliente == null || modeloBultos.getRowCount() == 0) {
            Dialogos.error(this, "Elegid un cliente y añadid al menos un bulto.");
            return;
        }
        try {
            EnvioCreado envio = dao.crearEnvio(cliente.nif(), modeloBultos.getFilas());
            Dialogos.info(this, "Envío " + envio.numPedido() + " creado con los bultos:\n"
                    + String.join("\n", envio.codigos()));
            modeloBultos.setFilas(java.util.List.of());
        } catch (Exception e) {
            Dialogos.error(this, e);
        }
    }
}
