package es.upm.etsisi.bd.logipack;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.regex.Pattern;

/**
 * Ejecuta un script SQL sentencia a sentencia, como haría el cliente de MySQL. Admite la directiva
 * {@code DELIMITER} que se usa para crear procedimientos, funciones y disparadores.
 *
 * <p>Las sentencias {@code USE}, {@code CREATE DATABASE} y {@code DROP DATABASE} se ignoran, para que
 * los scripts se carguen siempre en la base de datos de tests y nunca en otra.</p>
 */
final class EjecutorScripts {

    private EjecutorScripts() {
    }

    static void ejecutar(Connection conexion, Path fichero) throws IOException, SQLException {
        if (!Files.exists(fichero)) {
            throw new IOException("No se encuentra el script " + fichero.toAbsolutePath()
                    + " (revisad las rutas test.script.* de config.properties)");
        }
        String delimitador = ";";
        StringBuilder sentencia = new StringBuilder();
        int lineaInicio = 0;
        int numLinea = 0;
        try (BufferedReader in = Files.newBufferedReader(fichero, StandardCharsets.UTF_8);
             Statement st = conexion.createStatement()) {
            String linea;
            while ((linea = in.readLine()) != null) {
                numLinea++;
                String limpia = linea.strip();
                if (limpia.isEmpty() || limpia.startsWith("--") || limpia.startsWith("#")) {
                    continue;
                }
                if (sentencia.isEmpty() && limpia.toUpperCase().startsWith("DELIMITER ")) {
                    delimitador = limpia.substring("DELIMITER ".length()).strip();
                    continue;
                }
                if (sentencia.isEmpty()) {
                    lineaInicio = numLinea;
                }
                if (limpia.endsWith(delimitador)) {
                    sentencia.append(limpia, 0, limpia.length() - delimitador.length());
                    ejecutarSentencia(st, sentencia.toString(), fichero, lineaInicio);
                    sentencia.setLength(0);
                } else {
                    sentencia.append(linea).append('\n');
                }
            }
        }
        if (!sentencia.toString().isBlank()) {
            try (Statement st = conexion.createStatement()) {
                ejecutarSentencia(st, sentencia.toString(), fichero, lineaInicio);
            }
        }
    }

    private static final Pattern IGNORADAS = Pattern.compile(
            "^\\s*(USE\\s|(CREATE|DROP)\\s+(DATABASE|SCHEMA)\\s)", Pattern.CASE_INSENSITIVE);

    private static void ejecutarSentencia(Statement st, String sql, Path fichero, int linea) throws SQLException {
        if (sql.isBlank() || IGNORADAS.matcher(sql).find()) {
            return;
        }
        try {
            st.execute(sql);
        } catch (SQLException e) {
            throw new SQLException("Error en " + fichero.getFileName() + ", sentencia de la línea " + linea
                    + ": " + e.getMessage(), e.getSQLState(), e.getErrorCode(), e);
        }
    }
}
