package org.example;

import org.example.models.MascotaJson;
import org.example.services.FicherosService;

import java.io.IOException;
import java.nio.file.Path;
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
        } catch (IOException e) {
            System.err.println("Error al leer mascotas.json: " + e.getMessage());
        }
    }
}
