package es.upm.etsisi.bd.logipack.dao;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Apertura de conexiones a la base de datos de LogiPack Express.
 *
 * <p>Los datos de conexión (URL, usuario y contraseña) se leen del fichero {@code config.properties}
 * que está en la carpeta del proyecto.</p>
 */
public final class ConexionBD {

    /** Fichero de configuración, relativo a la carpeta desde la que se arranca la aplicación. */
    public static final Path FICHERO_CONFIG = Path.of("config.properties");

    private ConexionBD() {
    }

    /**
     * Lee el fichero de configuración {@code config.properties}.
     */
    public static Properties leerConfiguracion() throws IOException {
        if (!Files.exists(FICHERO_CONFIG)) {
            throw new IOException("No se encuentra el fichero " + FICHERO_CONFIG.toAbsolutePath()
                    + ". Arrancad la aplicación desde la carpeta del proyecto.");
        }
        Properties config = new Properties();
        try (InputStream in = Files.newInputStream(FICHERO_CONFIG)) {
            config.load(in);
        }
        return config;
    }

    /**
     * Abre una conexión con la base de datos de la aplicación, usando los datos de {@code config.properties}.
     */
    public static Connection abrir() throws IOException, SQLException {
        Properties config = leerConfiguracion();
        return abrir(config.getProperty("db.url"), config.getProperty("db.usuario"), config.getProperty("db.password"));
    }

    /**
     * Abre una conexión JDBC con la base de datos indicada.
     *
     * @param url      URL JDBC, por ejemplo {@code jdbc:mysql://localhost:3306/logipack_express}
     * @param usuario  usuario de MySQL
     * @param password contraseña del usuario
     * @return la conexión abierta
     */
    public static Connection abrir(String url, String usuario, String password) throws SQLException {
        // TODO Hueco 1: completar
        throw new UnsupportedOperationException("Hueco 1 sin completar");
    }
}
