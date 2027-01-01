package es.upm.etsisi.bd.logipack.modelo;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Factura de una empresa con sus importes calculados, tal y como la devuelve la vista {@code v_resumen_facturas}.
 */
public record ResumenFactura(
        String nifEmpresa,
        String razonSocial,
        int numero,
        LocalDate fechaExpedicion,
        String estado,
        int numEnvios,
        int numBultos,
        BigDecimal importeBruto,
        int descuentoPct,
        BigDecimal baseImponible,
        BigDecimal iva,
        BigDecimal total) {
}
