package es.upm.etsisi.bd.logipack.gui;

import javax.swing.JOptionPane;
import java.awt.Component;
import java.sql.SQLException;

/**
 * Mensajes al usuario.
 */
final class Dialogos {

    private Dialogos() {
    }

    static void info(Component padre, String mensaje) {
        JOptionPane.showMessageDialog(padre, mensaje, "LogiPack Express", JOptionPane.INFORMATION_MESSAGE);
    }

    static void error(Component padre, String mensaje) {
        JOptionPane.showMessageDialog(padre, mensaje, "LogiPack Express", JOptionPane.ERROR_MESSAGE);
    }

    /**
     * Informa de un error producido al cargar los datos iniciales de una pestaña. Si se debe a un hueco
     * sin completar, no se muestra ninguna ventana (la pestaña queda vacía) para no llenar la pantalla de
     * avisos al arrancar; el resto de errores se muestran como siempre.
     */
    static void errorAlCargar(Component padre, Exception e) {
        if (e instanceof UnsupportedOperationException) {
            System.err.println("Aviso: " + e.getMessage());
        } else {
            error(padre, e);
        }
    }

    /**
     * Muestra un error producido al acceder a la base de datos. Si es un error lanzado con {@code SIGNAL}
     * desde un procedimiento o disparador (SQLSTATE 45000), se muestra solo su mensaje.
     */
    static void error(Component padre, Exception e) {
        if (e instanceof SQLException sql) {
            if ("45000".equals(sql.getSQLState())) {
                error(padre, sql.getMessage());
            } else {
                error(padre, "Error de la base de datos (SQLSTATE " + sql.getSQLState() + ", código "
                        + sql.getErrorCode() + "):\n" + sql.getMessage());
            }
        } else if (e instanceof UnsupportedOperationException) {
            error(padre, "Funcionalidad sin implementar:\n" + e.getMessage());
        } else {
            error(padre, e.getClass().getSimpleName() + ": " + e.getMessage());
        }
    }
}
