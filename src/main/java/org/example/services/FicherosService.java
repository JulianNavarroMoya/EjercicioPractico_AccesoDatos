package org.example.services;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.example.models.MascotaJson;

import java.io.IOException;
import java.nio.file.Path;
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
}
