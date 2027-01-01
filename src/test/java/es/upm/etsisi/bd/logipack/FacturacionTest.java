package es.upm.etsisi.bd.logipack;

import es.upm.etsisi.bd.logipack.dao.LogiPackDAO;
import es.upm.etsisi.bd.logipack.modelo.ResumenFactura;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("Huecos 10 y 11: facturación")
class FacturacionTest {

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
    @DisplayName("Hueco 10: facturasEmpresa() devuelve las facturas de la empresa con sus importes")
    void facturasEmpresa() throws Exception {
        List<ResumenFactura> facturas = dao.facturasEmpresa("B28245892");
        assertEquals(2, facturas.size(), "Número de facturas");

        comprobar(facturas.get(0), 7, LocalDate.of(2026, 7, 31), "Cobrada", 229, 278,
                "1573.56", 15, "1337.53", "280.88", "1618.41");
        comprobar(facturas.get(1), 8, LocalDate.of(2026, 8, 31), "Cobrada", 156, 190,
                "1121.22", 10, "1009.10", "211.91", "1221.01");
    }

    private static void comprobar(ResumenFactura f, int numero, LocalDate fecha, String estado, int envios,
                                  int bultos, String bruto, int descuento, String base, String iva, String total) {
        String factura = "Factura " + numero + ": ";
        assertEquals("B28245892", f.nifEmpresa(), factura + "NIF");
        assertEquals("Moda Urbana Atelier S.L.", f.razonSocial(), factura + "razón social");
        assertEquals(numero, f.numero(), factura + "número");
        assertEquals(fecha, f.fechaExpedicion(), factura + "fecha de expedición");
        assertEquals(estado, f.estado(), factura + "estado");
        assertEquals(envios, f.numEnvios(), factura + "número de envíos");
        assertEquals(bultos, f.numBultos(), factura + "número de bultos");
        assertDecimal(bruto, f.importeBruto(), factura + "importe bruto");
        assertEquals(descuento, f.descuentoPct(), factura + "descuento");
        assertDecimal(base, f.baseImponible(), factura + "base imponible");
        assertDecimal(iva, f.iva(), factura + "IVA");
        assertDecimal(total, f.total(), factura + "total");
    }

    private static void assertDecimal(String esperado, BigDecimal real, String mensaje) {
        assertNotNull(real, mensaje);
        assertEquals(0, new BigDecimal(esperado).compareTo(real), mensaje + ": esperado " + esperado + ", obtenido " + real);
    }

    @Test
    @DisplayName("Hueco 10: facturasEmpresa() devuelve una lista vacía si la empresa no tiene facturas")
    void facturasEmpresaSinFacturas() throws Exception {
        assertTrue(dao.facturasEmpresa("B00000000").isEmpty());
    }

    @Test
    @DisplayName("Hueco 11: generarFactura() crea la factura y devuelve su número")
    void generarFactura() throws Exception {
        Integer numero = dao.generarFactura("A08524605", 9, 2026);
        assertEquals(9, numero, "Número de la nueva factura");

        List<ResumenFactura> facturas = dao.facturasEmpresa("A08524605");
        ResumenFactura nueva = facturas.get(facturas.size() - 1);
        assertEquals(9, nueva.numero());
        assertEquals(LocalDate.of(2026, 9, 30), nueva.fechaExpedicion());
        assertEquals("Pendiente", nueva.estado());
        assertEquals(71, nueva.numEnvios(), "Envíos facturados");

        assertNull(dao.generarFactura("A08524605", 9, 2026),
                "Una segunda llamada no debe crear otra factura y debe devolver null");
        assertEquals(facturas.size(), dao.facturasEmpresa("A08524605").size());
    }

    @Test
    @DisplayName("Hueco 11: generarFactura() devuelve null si no hay nada que facturar")
    void generarFacturaSinNadaQueFacturar() throws Exception {
        int antes = dao.facturasEmpresa("B46895942").size();
        assertNull(dao.generarFactura("B46895942", 1, 2026));
        assertEquals(antes, dao.facturasEmpresa("B46895942").size());
    }

    @Test
    @DisplayName("Hueco 11: generarFactura() lanza SQLException si la empresa no existe")
    void generarFacturaEmpresaInexistente() {
        assertThrows(SQLException.class, () -> dao.generarFactura("B00000000", 9, 2026));
    }
}
