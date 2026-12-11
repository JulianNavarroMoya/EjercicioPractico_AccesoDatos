package org.example.models;

import java.time.LocalDate;
import java.util.List;

/**
 * Mascota tal y como viene en mascotas.json. No se persiste.
 */
public record MascotaJson(
        String nombre,
        String especie,
        LocalDate fechaNacimiento,
        String nombreDueno,
        String telefonoDueno,
        List<VisitaJson> visitas) {
}
