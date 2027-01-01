package es.upm.etsisi.bd.logipack.modelo;

import java.math.BigDecimal;

/**
 * Datos de un bulto que se va a dar de alta en un nuevo envío. Las medidas van en centímetros y el
 * peso en kilos. El valor declarado puede ser {@code null}.
 */
public record NuevoBulto(
        BigDecimal peso,
        BigDecimal alto,
        BigDecimal ancho,
        BigDecimal largo,
        boolean urgente,
        boolean fragil,
        boolean refrigerado,
        boolean seguro,
        BigDecimal valorDeclarado,
        String direccionDestino) {
}
