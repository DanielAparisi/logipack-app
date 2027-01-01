package es.upm.etsisi.bd.logipack;

import es.upm.etsisi.bd.logipack.dao.LogiPackDAO;
import es.upm.etsisi.bd.logipack.modelo.Bulto;
import es.upm.etsisi.bd.logipack.modelo.Transicion;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("Huecos 4, 5 y 6: seguimiento de bultos")
class SeguimientoTest {

    private static LogiPackDAO dao;

    @BeforeAll
    static void abrir() throws Exception {
        dao = BaseDatosPrueba.dao();
    }

    @AfterAll
    static void cerrar() throws Exception {
        dao.close();
    }

    @Test
    @DisplayName("Hueco 4: buscarBulto() devuelve todos los datos de un bulto existente")
    void buscarBultoExistente() throws Exception {
        Optional<Bulto> resultado = dao.buscarBulto("LP-2026-10463");
        assertTrue(resultado.isPresent(), "El bulto LP-2026-10463 existe");
        Bulto b = resultado.get();
        assertEquals("LP-2026-10463", b.codigo());
        assertEquals(260015, b.numPedido());
        assertEquals("B08781155", b.nifCliente());
        assertEquals(0, new BigDecimal("3.34").compareTo(b.peso()), "peso");
        assertEquals(0, new BigDecimal("21").compareTo(b.alto()), "alto");
        assertEquals(0, new BigDecimal("32").compareTo(b.ancho()), "ancho");
        assertEquals(0, new BigDecimal("30").compareTo(b.largo()), "largo");
        assertFalse(b.urgente(), "urgente");
        assertTrue(b.fragil(), "frágil");
        assertFalse(b.refrigerado(), "refrigerado");
        assertFalse(b.seguro(), "seguro");
        assertEquals(0, new BigDecimal("32.13").compareTo(b.valorDeclarado()), "valor declarado");
        assertEquals("Carrer de Pallars 193, 08005 Barcelona", b.origen());
        assertEquals("Calle de José del Hierro 46, 1º B, 28027 Madrid", b.direccionDestino());
        assertEquals("Entregado", b.estadoActual());
    }

    @Test
    @DisplayName("Hueco 4: buscarBulto() devuelve un Optional vacío si el bulto no existe")
    void buscarBultoInexistente() throws Exception {
        assertTrue(dao.buscarBulto("LP-2026-00000").isEmpty());
    }

    @Test
    @DisplayName("Hueco 5: historial() devuelve las transiciones en orden cronológico")
    void historial() throws Exception {
        List<Transicion> h = dao.historial("LP-2026-10463");
        assertEquals(10, h.size(), "Número de transiciones");

        Transicion primera = h.get(0);
        assertEquals(LocalDateTime.of(2026, 7, 1, 8, 48, 46, 818_000_000), primera.fechaHora(),
                "Fecha y hora (con milisegundos) de la primera transición");
        assertEquals("Registrado", primera.estado());
        assertNull(primera.ubicacion());
        assertNull(primera.empleado());
        assertEquals("Alta registrada por integración API", primera.observaciones());

        Transicion cuarta = h.get(3);
        assertEquals("En Centro Intermedio", cuarta.estado());
        assertEquals("Centro Logístico Madrid-Coslada", cuarta.ubicacion());
        assertEquals("Francisco Vila Gil", cuarta.empleado());
        assertNull(cuarta.observaciones());

        assertEquals("Entregado", h.get(9).estado());
        for (int i = 1; i < h.size(); i++) {
            assertTrue(h.get(i - 1).fechaHora().isBefore(h.get(i).fechaHora()), "Orden cronológico");
        }
    }

    @Test
    @DisplayName("Hueco 5: historial() devuelve una lista vacía si el bulto no existe")
    void historialInexistente() throws Exception {
        assertTrue(dao.historial("LP-2026-00000").isEmpty());
    }

    @Test
    @DisplayName("Hueco 6: registrarTransicion() registra el cambio de estado")
    void registrarTransicion() throws Exception {
        String codigo = "LP-2026-16286";
        int antes = dao.historial(codigo).size();

        dao.registrarTransicion(codigo, "Incidencia", "", null, "  ", null, "Prueba desde JUnit");

        List<Transicion> h = dao.historial(codigo);
        assertEquals(antes + 1, h.size(), "Debe haber una transición más");
        Transicion ultima = h.get(h.size() - 1);
        assertEquals("Incidencia", ultima.estado());
        assertEquals("Prueba desde JUnit", ultima.observaciones());
        assertNull(ultima.ubicacion(), "Los parámetros vacíos deben guardarse como NULL");
        assertEquals("Incidencia", dao.buscarBulto(codigo).orElseThrow().estadoActual());
    }

    @Test
    @DisplayName("Hueco 6: registrarTransicion() guarda centro, vehículo, destino y empleado")
    void registrarTransicionCompleta() throws Exception {
        String codigo = "LP-2026-16291";
        dao.registrarTransicion(codigo, "Incidencia", "CD-MAD-01", "2091 NVH",
                "Calle de José del Hierro 46, 1º B, 28027 Madrid", "42409384Y", "");

        try (var c = BaseDatosPrueba.conectar(); var st = c.createStatement();
             var rs = st.executeQuery("SELECT codigo_centro, matricula_vehiculo, direccion_destino, dni_empleado, observaciones "
                     + "FROM transicion WHERE codigo_seguimiento = '" + codigo + "' "
                     + "ORDER BY fecha_hora DESC LIMIT 1")) {
            assertTrue(rs.next());
            assertEquals("CD-MAD-01", rs.getString(1));
            assertEquals("2091 NVH", rs.getString(2));
            assertEquals("Calle de José del Hierro 46, 1º B, 28027 Madrid", rs.getString(3));
            assertEquals("42409384Y", rs.getString(4));
            assertNull(rs.getString(5), "Las observaciones vacías deben guardarse como NULL");
        }
    }

    @Test
    @DisplayName("Hueco 6: registrarTransicion() lanza SQLException si el procedimiento rechaza el cambio")
    void registrarTransicionRechazada() {
        SQLException e = assertThrows(SQLException.class,
                () -> dao.registrarTransicion("LP-2026-10463", "En Reparto", null, null, null, null, null),
                "Un bulto entregado no puede cambiar de estado");
        assertEquals("45000", e.getSQLState(), "El error debe venir del SIGNAL del procedimiento");

        assertThrows(SQLException.class,
                () -> dao.registrarTransicion("LP-2026-00000", "En Reparto", null, null, null, null, null),
                "Un bulto inexistente no puede cambiar de estado");
        assertThrows(SQLException.class,
                () -> dao.registrarTransicion("LP-2026-16293", "Perdido", null, null, null, null, null),
                "El estado debe ser válido");
    }
}
