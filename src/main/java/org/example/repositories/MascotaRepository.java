package org.example.repositories;

import org.example.models.Mascota;
import org.hibernate.Session;

import java.util.List;

/**
 * Repositorio de la entidad Mascota.
 */
public class MascotaRepository implements Repository<Mascota, Integer> {

    @Override
    public Mascota findById(Session session, Integer id) {
        return session.find(Mascota.class, id);
    }

    @Override
    public List<Mascota> findAll(Session session) {
        return session.createQuery("FROM Mascota", Mascota.class).getResultList();
    }

    @Override
    public void save(Session session, Mascota mascota) {
        session.persist(mascota);
    }

    @Override
    public void delete(Session session, Mascota mascota) {
        session.remove(mascota);
    }
}
