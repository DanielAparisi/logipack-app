package es.upm.etsisi.bd.logipack;

import es.upm.etsisi.bd.logipack.dao.LogiPackDAO;
import es.upm.etsisi.bd.logipack.modelo.Bulto;
import es.upm.etsisi.bd.logipack.modelo.EnvioCreado;
import es.upm.etsisi.bd.logipack.modelo.NuevoBulto;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("Huecos 7 y 8: alta de envíos")
class NuevoEnvioTest {

    private static final String DESTINO_1 = "Calle de José del Hierro 46, 1º B, 28027 Madrid";
    private static final String DESTINO_2 = "Punto LogiPack Sol - Calle del Carmen 22, 28013 Madrid";

    private static LogiPackDAO dao;
    private static Connection conexion;

    @BeforeAll
    static void abrir() throws Exception {
        dao = BaseDatosPrueba.dao();
        conexion = BaseDatosPrueba.conectar();
    }

    @AfterAll
    static void cerrar() throws Exception {
        dao.close();
        conexion.close();
    }

    private static NuevoBulto bulto(String peso, String alto, String ancho, String largo, boolean urgente,
                                     boolean seguro, String valor, String destino) {
        return new NuevoBulto(new BigDecimal(peso), new BigDecimal(alto), new BigDecimal(ancho), new BigDecimal(largo),
                urgente, false, false, seguro, valor == null ? null : new BigDecimal(valor), destino);
    }

    @Test
    @DisplayName("Hueco 7: calcularCoste() usa la función CalcularCostoEnvio")
    void calcularCoste() throws Exception {
        // Peso real mayor que el volumétrico (0,2 kg)
        assertEquals(new BigDecimal("3.00"), dao.calcularCoste(bulto("2", "10", "10", "10", false, false, "100", DESTINO_1)));
        // Peso volumétrico (24 kg), urgente y con seguro de un valor mayor que 500 €
        assertEquals(new BigDecimal("74.00"), dao.calcularCoste(bulto("5", "60", "40", "50", true, true, "1000", DESTINO_1)));
        // Con seguro pero sin superar los 500 €
        assertEquals(new BigDecimal("1.50"), dao.calcularCoste(bulto("1", "10", "10", "10", false, true, "500", DESTINO_1)));
        // Sin valor declarado
        assertEquals(new BigDecimal("3.50"), dao.calcularCoste(bulto("2.333", "1", "1", "1", false, false, null, DESTINO_1)));
    }

    @Test
    @DisplayName("Hueco 8: crearEnvio() inserta el envío, sus bultos y sus transiciones iniciales")
    void crearEnvio() throws Exception {
        long pedidoEsperado = BaseDatosPrueba.numero(conexion, "SELECT MAX(num_pedido) + 1 FROM envio");
        long numBultoEsperado = BaseDatosPrueba.numero(conexion,
                "SELECT MAX(CAST(SUBSTRING(codigo_seguimiento, 9) AS UNSIGNED)) + 1 FROM bulto");

        EnvioCreado envio = dao.crearEnvio("X6913159A", List.of(
                bulto("1.5", "20", "30", "40", false, false, "40", DESTINO_1),
                bulto("12", "50", "50", "50", true, true, "800", DESTINO_2)));

        assertEquals(pedidoEsperado, envio.numPedido(), "Número de pedido");
        assertEquals(List.of(LogiPackDAO.codigoSeguimiento((int) numBultoEsperado),
                        LogiPackDAO.codigoSeguimiento((int) numBultoEsperado + 1)),
                envio.codigos(), "Códigos de seguimiento");
        assertTrue(dao.getConexion().getAutoCommit(), "Al terminar, la conexión debe volver a autoCommit");

        assertEquals(1, BaseDatosPrueba.numero(conexion,
                "SELECT COUNT(*) FROM envio WHERE nif_cliente = 'X6913159A' AND num_pedido = " + envio.numPedido()));

        Bulto segundo = dao.buscarBulto(envio.codigos().get(1)).orElseThrow();
        assertEquals(envio.numPedido(), segundo.numPedido());
        assertEquals("X6913159A", segundo.nifCliente());
        assertEquals(0, new BigDecimal("12").compareTo(segundo.peso()));
        assertTrue(segundo.urgente());
        assertTrue(segundo.seguro());
        assertEquals(DESTINO_2, segundo.direccionDestino());
        assertEquals("Registrado", segundo.estadoActual(), "Cada bulto debe tener la transición 'Registrado'");
        assertEquals(1, dao.historial(envio.codigos().get(0)).size());
    }

    @Test
    @DisplayName("Hueco 8: crearEnvio() deshace todo si falla una inserción (transacción)")
    void crearEnvioDeshaceTodo() throws Exception {
        long enviosAntes = BaseDatosPrueba.numero(conexion, "SELECT COUNT(*) FROM envio");
        long bultosAntes = BaseDatosPrueba.numero(conexion, "SELECT COUNT(*) FROM bulto");
        long transicionesAntes = BaseDatosPrueba.numero(conexion, "SELECT COUNT(*) FROM transicion");

        // El segundo bulto va a un destino que no existe: falla la clave foránea
        assertThrows(SQLException.class, () -> dao.crearEnvio("X6913159A", List.of(
                bulto("1", "10", "10", "10", false, false, "10", DESTINO_1),
                bulto("1", "10", "10", "10", false, false, "10", "Calle que no existe 1, 00000 Ninguna parte"))));

        assertEquals(enviosAntes, BaseDatosPrueba.numero(conexion, "SELECT COUNT(*) FROM envio"),
                "No debe quedar el envío");
        assertEquals(bultosAntes, BaseDatosPrueba.numero(conexion, "SELECT COUNT(*) FROM bulto"),
                "No debe quedar ningún bulto");
        assertEquals(transicionesAntes, BaseDatosPrueba.numero(conexion, "SELECT COUNT(*) FROM transicion"),
                "No debe quedar ninguna transición");
        assertTrue(dao.getConexion().getAutoCommit(), "Al terminar, la conexión debe volver a autoCommit");
    }
}
