package org.example;

import org.example.models.MascotaJson;
import org.example.services.FicherosService;

import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        FicherosService ficheros = new FicherosService();

        try {
            List<MascotaJson> mascotas = ficheros.leerMascotas(Path.of("src/main/resources/mascotas.json"));
            System.out.println("Mascotas leídas: " + mascotas.size());
            for (MascotaJson mascota : mascotas) {
                System.out.println(mascota.nombre() + " - " + mascota.especie()
                        + " - dueño: " + mascota.nombreDueno()
                        + " - visitas: " + mascota.visitas().size());
            }

            // H2: agenda del día con la visita más reciente de los datos.
            LocalDate fecha = LocalDate.of(2026, 11, 20);
            ficheros.generarAgenda(mascotas, fecha);
            System.out.println("Agenda generada en agenda-" + fecha + ".txt");
        } catch (IOException e) {
            System.err.println("Error al leer mascotas.json: " + e.getMessage());
        }
    }
}
