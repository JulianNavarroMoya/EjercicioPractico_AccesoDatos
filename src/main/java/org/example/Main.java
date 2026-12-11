package org.example;

import org.example.models.Mascota;
import org.example.models.MascotaJson;
import org.example.models.Visita;
import org.example.services.FicherosService;
import org.example.services.HibernateService;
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

            // H6: mascota nueva con sus visitas, guardada en una sola operación.
            HibernateService hibernate = new HibernateService(SessionFactoryProvider.getSessionFactory());

            Mascota nueva = new Mascota();
            nueva.setNombre("Rocky");
            nueva.setEspecie("Perro");
            nueva.setFechaNacimiento(LocalDate.of(2024, 3, 10));
            nueva.setNombreDueno("Lucía Navarro");
            nueva.setTelefonoDueno("699555111");
            nueva.setUltimaVisita(LocalDate.of(2026, 12, 9));

            Visita vacunacion = new Visita();
            vacunacion.setFecha(LocalDate.of(2026, 12, 5));
            vacunacion.setMotivo("Vacunación");
            vacunacion.setImporte(new BigDecimal("40.00"));
            nueva.addVisita(vacunacion);

            Visita revision = new Visita();
            revision.setFecha(LocalDate.of(2026, 12, 9));
            revision.setMotivo("Revisión");
            revision.setImporte(new BigDecimal("25.00"));
            nueva.addVisita(revision);

            Integer idNueva = hibernate.guardarMascotaConVisitas(nueva);
            System.out.println("Mascota guardada con id: " + idNueva);

            // H7: ficha completa de la mascota guardada.
            Mascota ficha = hibernate.buscarFichaCompleta(idNueva);
            System.out.println("Ficha completa de la mascota " + idNueva + ":");
            if (ficha != null) {
                System.out.println("  " + ficha);
                for (Visita visita : ficha.getVisitas()) {
                    System.out.println("  " + visita.getFecha() + " - " + visita.getMotivo()
                            + " - " + visita.getImporte());
                }
            }

            // H8: mover la visita de H4 de Luna (id 1) a Milo (id 2).
            hibernate.moverVisita(idVisita, 2);
            System.out.println("Visita " + idVisita + " movida a la mascota 2");

            Mascota luna = hibernate.buscarFichaCompleta(1);
            Mascota milo = hibernate.buscarFichaCompleta(2);
            System.out.println("Luna tiene ahora " + luna.getVisitas().size() + " visitas");
            System.out.println("Milo tiene ahora " + milo.getVisitas().size() + " visitas");

            // H9: visitas de más de 30 €, de mayor a menor importe.
            System.out.println("Visitas de más de 30.00 €:");
            for (Visita visita : hibernate.visitasCaras(new BigDecimal("30.00"))) {
                System.out.println("  " + visita.getFecha() + " - " + visita.getMotivo()
                        + " - " + visita.getImporte()
                        + " - " + visita.getMascota().getNombre()
                        + " (" + visita.getMascota().getNombreDueno() + ")");
            }
        } catch (SQLException e) {
            System.err.println("Error de base de datos: " + e.getMessage());
        } catch (IOException e) {
            System.err.println("Error al leer mascotas.json: " + e.getMessage());
        }
    }
}
