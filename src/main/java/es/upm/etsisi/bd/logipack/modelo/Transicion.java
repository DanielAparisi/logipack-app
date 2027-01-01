package es.upm.etsisi.bd.logipack.modelo;

import java.time.LocalDateTime;

/**
 * Un cambio de estado del historial de un bulto, tal y como lo devuelve la vista {@code v_historial}.
 *
 * @param ubicacion     destino, vehículo o centro de la transición (el primero que esté informado)
 * @param empleado      nombre del empleado que hizo el escaneo, o {@code null}
 */
public record Transicion(
        LocalDateTime fechaHora,
        String estado,
        String ubicacion,
        String empleado,
        String observaciones) {
}
