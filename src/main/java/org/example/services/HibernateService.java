package org.example.services;

import org.example.models.Mascota;
import org.example.models.Visita;
import org.example.repositories.MascotaRepository;
import org.example.repositories.VisitaRepository;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;

import java.math.BigDecimal;
import java.util.List;

/**
 * Servicio de Hibernate de la clínica: fichas y visitas.
 */
public class HibernateService {

    private final SessionFactory sessionFactory;
    private final MascotaRepository mascotaRepository = new MascotaRepository();
    private final VisitaRepository visitaRepository = new VisitaRepository();

    public HibernateService(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }

    /**
     * Guarda una mascota nueva junto con sus visitas (cascada desde Mascota).
     *
     * @return id de la mascota guardada
     */
    public Integer guardarMascotaConVisitas(Mascota mascota) {
        try (Session session = sessionFactory.openSession()) {
            Transaction transaccion = session.beginTransaction();
            try {
                mascotaRepository.save(session, mascota);
                transaccion.commit();
            } catch (RuntimeException e) {
                transaccion.rollback();
                throw e;
            }
            return mascota.getId();
        }
    }

    /**
     * Devuelve la ficha completa de una mascota, con todas sus visitas.
     */
    public Mascota buscarFichaCompleta(int id) {
        try (Session session = sessionFactory.openSession()) {
            return mascotaRepository.findByIdConVisitas(session, id);
        }
    }

    /**
     * Mueve una visita de su mascota actual a otra mascota.
     * La fecha, el motivo y el importe no cambian.
     */
    public void moverVisita(int idVisita, int idMascotaDestino) {
        try (Session session = sessionFactory.openSession()) {
            Transaction transaccion = session.beginTransaction();
            try {
                Visita visita = visitaRepository.findById(session, idVisita);
                Mascota destino = mascotaRepository.findById(session, idMascotaDestino);
                if (visita == null || destino == null) {
                    throw new IllegalArgumentException("Visita o mascota de destino no encontrada");
                }

                Mascota origen = visita.getMascota();
                origen.getVisitas().remove(visita);
                destino.addVisita(visita);

                transaccion.commit();
            } catch (RuntimeException e) {
                transaccion.rollback();
                throw e;
            }
        }
    }

    /**
     * Visitas cuyo importe supera el mínimo, de mayor a menor importe.
     */
    public List<Visita> visitasCaras(BigDecimal importeMinimo) {
        try (Session session = sessionFactory.openSession()) {
            return visitaRepository.findCaras(session, importeMinimo);
        }
    }
}
