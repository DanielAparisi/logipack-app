package es.upm.etsisi.bd.logipack.modelo;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Manifiesto de carga con la carga actual y los límites de su vehículo, tal y como lo devuelve la vista
 * {@code v_carga_manifiesto}. El peso va en kilos y el volumen en metros cúbicos.
 */
public record CargaManifiesto(
        int id,
        LocalDate fecha,
        String franja,
        String centroOrigen,
        String centroDestino,
        String matricula,
        int numBultos,
        BigDecimal pesoTotal,
        BigDecimal mma,
        BigDecimal volumenTotal,
        BigDecimal volumenVehiculo) {
}
