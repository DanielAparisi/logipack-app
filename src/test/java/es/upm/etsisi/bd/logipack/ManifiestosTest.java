package es.upm.etsisi.bd.logipack;

import es.upm.etsisi.bd.logipack.dao.LogiPackDAO;
import es.upm.etsisi.bd.logipack.modelo.CargaManifiesto;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("Huecos 12 y 13: manifiestos de carga")
class ManifiestosTest {

    /** Bulto de prueba que pesa más que cualquier vehículo. */
    private static final String BULTO_PESADO = "LP-2026-00001";

    private static LogiPackDAO dao;
    private static Connection conexion;

    @BeforeAll
    static void abrir() throws Exception {
        dao = BaseDatosPrueba.dao();
        conexion = BaseDatosPrueba.conectar();
        BaseDatosPrueba.ejecutar(conexion, """
                INSERT IGNORE INTO bulto (codigo_seguimiento, peso, ancho, alto, largo, num_pedido, direccion_destino)
                VALUES ('%s', 45000, 100, 100, 100, 260001, 'Avenida de Algorta 107, 3º A, 48990 Getxo')
                """.formatted(BULTO_PESADO));
    }

    @AfterAll
    static void cerrar() throws Exception {
        dao.close();
        conexion.close();
    }

    private static long bultosEnManifiesto(int id) throws Exception {
        return BaseDatosPrueba.numero(conexion, "SELECT COUNT(*) FROM manifiesto_bulto WHERE id_manifiesto = " + id);
    }

    @Test
    @DisplayName("Hueco 12: listarManifiestos() devuelve todos los manifiestos con su carga")
    void listarManifiestos() throws Exception {
        List<CargaManifiesto> manifiestos = dao.listarManifiestos();
        assertEquals(1097, manifiestos.size(), "Número de manifiestos");
        assertEquals(2093, manifiestos.get(0).id(), "El primero debe ser el más reciente");

        CargaManifiesto m = manifiestos.stream().filter(x -> x.id() == 1001).findFirst().orElseThrow();
        assertEquals(LocalDate.of(2026, 7, 1), m.fecha());
        assertEquals("22:00-06:00", m.franja());
        assertEquals("CD-MAD-01", m.centroOrigen());
        assertEquals("CD-BIO-01", m.centroDestino());
        assertEquals("5300 MCN", m.matricula());
        assertEquals(2, m.numBultos());
        assertEquals(0, new BigDecimal("3.86").compareTo(m.pesoTotal()), "peso total");
        assertEquals(0, new BigDecimal("40000").compareTo(m.mma()), "MMA");
        assertEquals(0, new BigDecimal("0.0387").compareTo(m.volumenTotal()), "volumen total");
        assertEquals(0, new BigDecimal("90").compareTo(m.volumenVehiculo()), "volumen del vehículo");
    }

    @Test
    @DisplayName("Hueco 13: cargarBultosEnManifiesto() añade los bultos al manifiesto")
    void cargarBultos() throws Exception {
        long antes = bultosEnManifiesto(1003);
        dao.cargarBultosEnManifiesto(1003, List.of("LP-2026-16325", "LP-2026-16298"));
        assertEquals(antes + 2, bultosEnManifiesto(1003));
        assertTrue(dao.getConexion().getAutoCommit(), "Al terminar, la conexión debe volver a autoCommit");
    }

    @Test
    @DisplayName("Hueco 13: si el disparador rechaza un bulto, no se carga ninguno (transacción)")
    void cargarBultosDeshaceTodo() throws Exception {
        long antes = bultosEnManifiesto(1002);
        SQLException e = assertThrows(SQLException.class,
                () -> dao.cargarBultosEnManifiesto(1002, List.of("LP-2026-16322", BULTO_PESADO)));
        assertEquals("45000", e.getSQLState(), "El error debe venir del disparador CheckCapacidadVehiculo");
        assertEquals(antes, bultosEnManifiesto(1002), "No debe haberse cargado ningún bulto");
        assertTrue(dao.getConexion().getAutoCommit(), "Al terminar, la conexión debe volver a autoCommit");
    }
}
