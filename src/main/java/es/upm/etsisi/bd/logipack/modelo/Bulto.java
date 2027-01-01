package es.upm.etsisi.bd.logipack.modelo;

import java.math.BigDecimal;

/**
 * Bulto (paquete) con los datos de su envío y su estado actual.
 *
 * @param estadoActual estado de la última transición del bulto, o {@code null} si no tiene ninguna
 */
public record Bulto(
        String codigo,
        int numPedido,
        String nifCliente,
        BigDecimal peso,
        BigDecimal alto,
        BigDecimal ancho,
        BigDecimal largo,
        boolean urgente,
        boolean fragil,
        boolean refrigerado,
        boolean seguro,
        BigDecimal valorDeclarado,
        String origen,
        String direccionDestino,
        String estadoActual) {
}
