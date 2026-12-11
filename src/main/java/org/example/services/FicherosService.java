package org.example.services;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.example.models.MascotaJson;
import org.example.models.VisitaJson;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Servicio de ficheros: lectura del JSON de mascotas y generación de la agenda.
 */
public class FicherosService {

    /**
     * Lee el fichero JSON indicado y devuelve sus mascotas en memoria.
     *
     * @param ruta ruta del fichero mascotas.json
     * @return lista de mascotas leídas
     */
    public List<MascotaJson> leerMascotas(Path ruta) throws IOException {
        ObjectMapper mapper = new ObjectMapper();
        // Necesario para convertir los textos ISO del JSON a LocalDate.
        mapper.registerModule(new JavaTimeModule());
        // El JSON trae id y ultimaVisita, que no existen en los records: se ignoran.
        mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

        return mapper.readValue(ruta.toFile(), new TypeReference<List<MascotaJson>>() {
        });
    }

    /**
     * Genera la agenda de un día en el fichero agenda-AAAA-MM-DD.txt.
     *
     * @param mascotas mascotas con sus visitas
     * @param fecha    día de la agenda
     */
    public void generarAgenda(List<MascotaJson> mascotas, LocalDate fecha) throws IOException {
        // Recojo solo las visitas de ese día, con el nombre de la mascota delante.
        List<String> visitasDelDia = new ArrayList<>();
        for (MascotaJson mascota : mascotas) {
            for (VisitaJson visita : mascota.visitas()) {
                if (visita.fecha().equals(fecha)) {
                    visitasDelDia.add(mascota.nombre() + " - " + visita.motivo());
                }
            }
        }
        // Ordenadas por nombre de mascota.
        visitasDelDia.sort(null);

        List<String> lineas = new ArrayList<>();
        lineas.add("AGENDA DEL " + fecha);
        lineas.add("====================");
        if (visitasDelDia.isEmpty()) {
            lineas.add("No hay visitas para este día.");
        } else {
            lineas.addAll(visitasDelDia);
        }
        lineas.add("");
        lineas.add("Total de visitas: " + visitasDelDia.size());

        // Files.write escribe en UTF-8 por defecto.
        Files.write(Path.of("agenda-" + fecha + ".txt"), lineas);
    }
}
