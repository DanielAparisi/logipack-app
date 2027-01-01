package es.upm.etsisi.bd.logipack.modelo;

import java.math.BigDecimal;

/**
 * Ocupación actual de un centro de distribución, tal y como la devuelve la vista {@code v_ocupacion_centros}.
 */
public record OcupacionCentro(
        String codigo,
        String nombre,
        String provincia,
        BigDecimal capacidad,
        int numBultos,
        BigDecimal volumenOcupado,
        BigDecimal porcentaje) {

    @Override
    public String toString() {
        return codigo + " - " + nombre;
    }
}
