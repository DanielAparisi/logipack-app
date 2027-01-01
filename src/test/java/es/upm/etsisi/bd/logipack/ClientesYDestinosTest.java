package es.upm.etsisi.bd.logipack;

import es.upm.etsisi.bd.logipack.dao.LogiPackDAO;
import es.upm.etsisi.bd.logipack.modelo.Cliente;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("Huecos 2 y 3: clientes y destinos")
class ClientesYDestinosTest {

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
    @DisplayName("Hueco 2: listarClientes() devuelve los 111 clientes con su nombre y su tipo")
    void listarClientes() throws Exception {
        List<Cliente> clientes = dao.listarClientes();
        assertEquals(111, clientes.size(), "Número de clientes");
        assertEquals(16, clientes.stream().filter(Cliente::esEmpresa).count(), "Número de empresas");
        assertTrue(clientes.contains(new Cliente("B28245892", "Moda Urbana Atelier S.L.", "Empresa")),
                "Debe aparecer la empresa B28245892 con su razón social");
        assertTrue(clientes.contains(new Cliente("X6913159A", "Mario Medina Román", "Particular")),
                "Debe aparecer el particular X6913159A con su nombre y apellidos");
    }

    @Test
    @DisplayName("Hueco 3: listarDestinos() devuelve todas las direcciones de destino")
    void listarDestinos() throws Exception {
        List<String> destinos = dao.listarDestinos();
        assertEquals(1673, destinos.size(), "Número de destinos");
        assertTrue(destinos.contains("Punto LogiPack Sol - Calle del Carmen 22, 28013 Madrid"));
    }
}
