package es.upm.etsisi.bd.logipack;

import es.upm.etsisi.bd.logipack.dao.ConexionBD;
import es.upm.etsisi.bd.logipack.dao.LogiPackDAO;

import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.Properties;

/**
 * Prepara la base de datos de tests. La primera vez que se pide una conexión, borra la base de datos
 * indicada en {@code test.db.url} y la vuelve a crear cargando los scripts de tablas, datos, rutinas y
 * vistas. Así todos los tests parten siempre de los mismos datos.
 */
final class BaseDatosPrueba {

    private static final String[] SCRIPTS = {
            "test.script.tablas", "test.script.datos", "test.script.rutinas", "test.script.vistas"};

    private static boolean preparada = false;

    private BaseDatosPrueba() {
    }

    /**
     * Configuración de {@code config.properties}. Cualquier valor se puede cambiar al lanzar los tests con
     * {@code -Dclave=valor}, por ejemplo {@code mvn test -Dtest.script.rutinas=../mis_rutinas.sql}.
     */
    static Properties configuracion() throws Exception {
        Properties config = ConexionBD.leerConfiguracion();
        for (String clave : config.stringPropertyNames()) {
            String valor = System.getProperty(clave);
            if (valor != null) {
                config.setProperty(clave, valor);
            }
        }
        return config;
    }

    static String url() throws Exception {
        return configuracion().getProperty("test.db.url");
    }

    static String usuario() throws Exception {
        return configuracion().getProperty("db.usuario");
    }

    static String password() throws Exception {
        return configuracion().getProperty("db.password");
    }

    /**
     * Abre una conexión con la base de datos de tests (sin usar {@link ConexionBD#abrir}, para que el resto
     * de tests funcionen aunque ese método esté aún sin completar).
     */
    static synchronized Connection conectar() throws Exception {
        if (!preparada) {
            preparar();
            preparada = true;
        }
        return DriverManager.getConnection(url(), usuario(), password());
    }

    static LogiPackDAO dao() throws Exception {
        return new LogiPackDAO(conectar());
    }

    private static void preparar() throws Exception {
        Properties config = configuracion();
        try (Connection c = DriverManager.getConnection(url(), usuario(), password())) {
            String bd = c.getCatalog();
            try (Statement st = c.createStatement()) {
                st.execute("DROP DATABASE IF EXISTS `" + bd + "`");
                st.execute("CREATE DATABASE `" + bd + "` CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci");
                st.execute("USE `" + bd + "`");
            }
            for (String clave : SCRIPTS) {
                EjecutorScripts.ejecutar(c, Path.of(config.getProperty(clave)));
            }
            System.out.println("Base de datos de tests '" + bd + "' preparada");
        }
    }

    /** Ejecuta una consulta que devuelve un único número. */
    static long numero(Connection c, String sql) throws Exception {
        try (Statement st = c.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            rs.next();
            return rs.getLong(1);
        }
    }

    /** Ejecuta una sentencia de modificación. */
    static void ejecutar(Connection c, String sql) throws Exception {
        try (Statement st = c.createStatement()) {
            st.executeUpdate(sql);
        }
    }
}
