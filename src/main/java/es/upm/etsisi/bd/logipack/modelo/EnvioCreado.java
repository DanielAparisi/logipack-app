package es.upm.etsisi.bd.logipack.modelo;

import java.util.List;

/**
 * Resultado de dar de alta un envío: su número de pedido y los códigos de seguimiento asignados a sus
 * bultos, en el mismo orden en que se pasaron.
 */
public record EnvioCreado(int numPedido, List<String> codigos) {
}
