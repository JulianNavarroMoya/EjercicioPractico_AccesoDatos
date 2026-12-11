package org.example;

import org.example.models.MascotaJson;
import org.example.services.FicherosService;
import org.example.services.JdbcService;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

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

            // H3: importar a MySQL solo las mascotas que no existan.
            JdbcService jdbc = new JdbcService(DataSourceFactory.getDataSource());
            int importadas = jdbc.importarMascotas(mascotas);
            System.out.println("Mascotas importadas: " + importadas);

            // H4: visita nueva para Luna (primera mascota importada, id 1).
            int idVisita = jdbc.registrarVisita(1, LocalDate.of(2026, 12, 11),
                    "Revisión anual", new BigDecimal("30.00"));
            System.out.println("Visita registrada con id: " + idVisita);

            // H5: importe total facturado por cada mascota.
            Map<Integer, BigDecimal> facturacion = jdbc.facturacionPorMascota();
            System.out.println("Facturación por mascota:");
            for (Map.Entry<Integer, BigDecimal> fila : facturacion.entrySet()) {
                System.out.println("  Mascota " + fila.getKey() + ": " + fila.getValue());
            }
        } catch (SQLException e) {
            System.err.println("Error de base de datos: " + e.getMessage());
        } catch (IOException e) {
            System.err.println("Error al leer mascotas.json: " + e.getMessage());
        }
    }
}
