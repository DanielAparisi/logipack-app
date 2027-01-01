package es.upm.etsisi.bd.logipack.gui;

import es.upm.etsisi.bd.logipack.dao.LogiPackDAO;
import es.upm.etsisi.bd.logipack.modelo.Bulto;
import es.upm.etsisi.bd.logipack.modelo.OcupacionCentro;
import es.upm.etsisi.bd.logipack.modelo.Transicion;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.time.format.DateTimeFormatter;
import java.util.Optional;

/**
 * Pestaña de seguimiento: buscar un bulto, ver su historial y registrar un nuevo movimiento.
 */
class PanelSeguimiento extends JPanel {

    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss.SSS");

    private final LogiPackDAO dao;

    private final JTextField campoCodigo = new JTextField("LP-2026-10463", 15);
    private final JTextArea detalle = new JTextArea(6, 40);
    private final ModeloTabla<Transicion> modeloHistorial = new ModeloTabla<>(
            t -> new Object[]{t.fechaHora().format(FORMATO_FECHA), t.estado(), t.ubicacion(), t.empleado(), t.observaciones()},
            "Fecha y hora", "Estado", "Ubicación", "Empleado", "Observaciones");

    private final JComboBox<String> comboEstado = new JComboBox<>(LogiPackDAO.ESTADOS.toArray(new String[0]));
    private final JComboBox<Object> comboCentro = new JComboBox<>();
    private final JTextField campoMatricula = new JTextField(10);
    private final JTextField campoDestino = new JTextField(30);
    private final JTextField campoDni = new JTextField(10);
    private final JTextField campoObservaciones = new JTextField(30);

    private String codigoActual;

    PanelSeguimiento(LogiPackDAO dao) {
        super(new BorderLayout(5, 5));
        this.dao = dao;
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        // Búsqueda
        JPanel busqueda = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton botonBuscar = new JButton("Buscar");
        busqueda.add(new JLabel("Código de seguimiento:"));
        busqueda.add(campoCodigo);
        busqueda.add(botonBuscar);
        botonBuscar.addActionListener(e -> buscar());
        campoCodigo.addActionListener(e -> buscar());
        add(busqueda, BorderLayout.NORTH);

        // Detalle e historial
        detalle.setEditable(false);
        detalle.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        JPanel centro = new JPanel(new BorderLayout(5, 5));
        centro.add(new JScrollPane(detalle), BorderLayout.NORTH);
        JTable tabla = new JTable(modeloHistorial);
        tabla.getColumnModel().getColumn(0).setPreferredWidth(150);
        tabla.getColumnModel().getColumn(2).setPreferredWidth(300);
        JScrollPane scrollTabla = new JScrollPane(tabla);
        scrollTabla.setBorder(BorderFactory.createTitledBorder("Historial"));
        centro.add(scrollTabla, BorderLayout.CENTER);
        add(centro, BorderLayout.CENTER);

        // Registro de un movimiento
        comboCentro.addItem("");
        try {
            for (OcupacionCentro c : dao.ocupacionCentros()) {
                comboCentro.addItem(c.codigo());
            }
        } catch (Exception e) {
            // Si no se pueden cargar los centros, el combo queda vacío
        }
        Formulario formulario = new Formulario()
                .campo("Nuevo estado:", comboEstado)
                .campo("Centro:", comboCentro)
                .campo("Matrícula vehículo:", campoMatricula)
                .campo("Dirección destino:", campoDestino)
                .campo("DNI empleado:", campoDni)
                .campo("Observaciones:", campoObservaciones);
        JButton botonRegistrar = new JButton("Registrar movimiento");
        botonRegistrar.addActionListener(e -> registrar());
        JPanel registro = new JPanel(new BorderLayout());
        registro.setBorder(BorderFactory.createTitledBorder("Registrar movimiento del bulto mostrado"));
        registro.add(formulario, BorderLayout.CENTER);
        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        botones.add(botonRegistrar);
        registro.add(botones, BorderLayout.SOUTH);
        add(registro, BorderLayout.SOUTH);
    }

    private void buscar() {
        String codigo = campoCodigo.getText().strip();
        try {
            Optional<Bulto> bulto = dao.buscarBulto(codigo);
            if (bulto.isEmpty()) {
                codigoActual = null;
                detalle.setText("No existe ningún bulto con el código " + codigo);
                modeloHistorial.setFilas(java.util.List.of());
                return;
            }
            codigoActual = codigo;
            mostrar(bulto.get());
            modeloHistorial.setFilas(dao.historial(codigo));
        } catch (Exception e) {
            Dialogos.error(this, e);
        }
    }

    private void mostrar(Bulto b) {
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("Código: %s    Pedido: %d    Cliente: %s%n", b.codigo(), b.numPedido(), b.nifCliente()));
        sb.append(String.format("Estado actual: %s%n", b.estadoActual()));
        sb.append(String.format("Peso: %s kg    Medidas: %s x %s x %s cm    Valor declarado: %s €%n",
                b.peso(), b.alto(), b.ancho(), b.largo(), b.valorDeclarado()));
        sb.append(String.format("Urgente: %s    Frágil: %s    Refrigerado: %s    Seguro: %s%n",
                siNo(b.urgente()), siNo(b.fragil()), siNo(b.refrigerado()), siNo(b.seguro())));
        sb.append(String.format("Origen:  %s%n", b.origen()));
        sb.append(String.format("Destino: %s", b.direccionDestino()));
        detalle.setText(sb.toString());
    }

    private static String siNo(boolean valor) {
        return valor ? "sí" : "no";
    }

    private void registrar() {
        if (codigoActual == null) {
            Dialogos.error(this, "Primero buscad un bulto.");
            return;
        }
        try {
            dao.registrarTransicion(codigoActual,
                    (String) comboEstado.getSelectedItem(),
                    String.valueOf(comboCentro.getSelectedItem()),
                    campoMatricula.getText(),
                    campoDestino.getText(),
                    campoDni.getText(),
                    campoObservaciones.getText());
            Dialogos.info(this, "Movimiento registrado.");
            buscar();
        } catch (Exception e) {
            Dialogos.error(this, e);
        }
    }
}
