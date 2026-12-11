package org.example.models;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Visita tal y como viene en mascotas.json. No se persiste.
 */
public record VisitaJson(
        LocalDate fecha,
        String motivo,
        BigDecimal importe) {
}
