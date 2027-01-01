package es.upm.etsisi.bd.logipack;

import es.upm.etsisi.bd.logipack.dao.LogiPackDAO;
import es.upm.etsisi.bd.logipack.modelo.OcupacionCentro;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

@DisplayName("Hueco 9: ocupación de los centros de distribución")
class CentrosTest {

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
    @DisplayName("Hueco 9: ocupacionCentros() devuelve todos los centros ordenados por ocupación")
    void ocupacionCentros() throws Exception {
        List<OcupacionCentro> centros = dao.ocupacionCentros();
        assertEquals(6, centros.size(), "Deben aparecer los 6 centros");
        assertEquals(List.of("CD-BCN-01", "CD-MAD-01", "CD-ZAZ-01", "CD-BIO-01", "CD-SVQ-01", "CD-VLC-01"),
                centros.stream().map(OcupacionCentro::codigo).toList(), "Orden de mayor a menor ocupación");

        OcupacionCentro bcn = centros.get(0);
        assertEquals("Centro Logístico Barcelona-El Prat", bcn.nombre());
        assertEquals("Barcelona", bcn.provincia());
        assertEquals(0, new BigDecimal("6200").compareTo(bcn.capacidad()), "capacidad");
        assertEquals(11, bcn.numBultos(), "bultos");
        assertEquals(0, new BigDecimal("0.3139").compareTo(bcn.volumenOcupado()), "volumen ocupado");
        assertEquals(0, new BigDecimal("0.005063").compareTo(bcn.porcentaje()), "porcentaje");

        OcupacionCentro vlc = centros.get(5);
        assertEquals(5, vlc.numBultos());
        assertEquals(0, new BigDecimal("0.000840").compareTo(vlc.porcentaje()), "porcentaje");
    }
}
