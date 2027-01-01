package es.upm.etsisi.bd.logipack.gui;

import es.upm.etsisi.bd.logipack.dao.LogiPackDAO;

import javax.swing.JFrame;
import javax.swing.JTabbedPane;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.sql.SQLException;

/**
 * Ventana principal de la aplicación, con una pestaña por cada área de trabajo.
 */
public class VentanaPrincipal extends JFrame {

    public VentanaPrincipal(LogiPackDAO dao) {
        super("LogiPack Express - Gestión de paquetería");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JTabbedPane pestanas = new JTabbedPane();
        pestanas.addTab("Seguimiento", new PanelSeguimiento(dao));
        pestanas.addTab("Nuevo envío", new PanelNuevoEnvio(dao));
        pestanas.addTab("Manifiestos", new PanelManifiestos(dao));
        pestanas.addTab("Centros", new PanelCentros(dao));
        pestanas.addTab("Facturación", new PanelFacturacion(dao));
        add(pestanas);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                try {
                    dao.close();
                } catch (SQLException ex) {
                    // La aplicación se cierra igualmente
                }
                System.exit(0);
            }
        });

        setSize(1150, 720);
        setLocationRelativeTo(null);
    }
}
