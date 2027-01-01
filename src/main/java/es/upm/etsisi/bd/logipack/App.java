package es.upm.etsisi.bd.logipack;

import es.upm.etsisi.bd.logipack.dao.ConexionBD;
import es.upm.etsisi.bd.logipack.dao.LogiPackDAO;
import es.upm.etsisi.bd.logipack.gui.VentanaPrincipal;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import java.sql.Connection;

/**
 * Punto de entrada de la aplicación de escritorio de LogiPack Express.
 *
 * <p>Se arranca desde la carpeta del proyecto con {@code mvn compile exec:java} o desde el IDE.</p>
 */
public class App {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                // Si no se puede, se usa el aspecto por defecto de Swing
            }

            LogiPackDAO dao;
            try {
                Connection conexion = ConexionBD.abrir();
                dao = new LogiPackDAO(conexion);
            } catch (Exception e) {
                JOptionPane.showMessageDialog(null,
                        "No se ha podido conectar con la base de datos:\n" + e.getMessage(),
                        "LogiPack Express", JOptionPane.ERROR_MESSAGE);
                System.exit(1);
                return;
            }
            new VentanaPrincipal(dao).setVisible(true);
        });
    }
}
