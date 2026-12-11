package org.example.services;

import org.example.models.Mascota;
import org.example.repositories.MascotaRepository;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;

/**
 * Servicio de Hibernate de la clínica: fichas y visitas.
 */
public class HibernateService {

    private final SessionFactory sessionFactory;
    private final MascotaRepository mascotaRepository = new MascotaRepository();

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
}
