package es.upm.etsisi.bd.logipack;

import es.upm.etsisi.bd.logipack.dao.ConexionBD;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("Hueco 1: conexión con la base de datos")
class ConexionBDTest {

    private static String catalogoEsperado;

    @BeforeAll
    static void preparar() throws Exception {
        try (Connection c = BaseDatosPrueba.conectar()) {
            catalogoEsperado = c.getCatalog();
        }
    }

    @Test
    @DisplayName("abrir() devuelve una conexión válida con la base de datos indicada")
    void abreConexion() throws Exception {
        try (Connection c = ConexionBD.abrir(BaseDatosPrueba.url(), BaseDatosPrueba.usuario(), BaseDatosPrueba.password())) {
            assertNotNull(c, "abrir() no debe devolver null");
            assertTrue(c.isValid(5), "La conexión debe estar abierta y ser válida");
            assertEquals(catalogoEsperado, c.getCatalog(), "La conexión debe usar la base de datos de la URL");
            assertTrue(c.getMetaData().getDatabaseProductName().contains("MySQL"));
        }
    }

    @Test
    @DisplayName("abrir() lanza SQLException si la contraseña es incorrecta")
    void fallaConPasswordIncorrecta() {
        assertThrows(SQLException.class,
                () -> ConexionBD.abrir(BaseDatosPrueba.url(), BaseDatosPrueba.usuario(), "contraseña-incorrecta-1234"));
    }
}
