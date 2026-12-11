package org.example.repositories;

import org.example.models.Visita;
import org.hibernate.Session;

import java.util.List;

/**
 * Repositorio de la entidad Visita.
 */
public class VisitaRepository implements Repository<Visita, Integer> {

    @Override
    public Visita findById(Session session, Integer id) {
        return session.find(Visita.class, id);
    }

    @Override
    public List<Visita> findAll(Session session) {
        return session.createQuery("FROM Visita", Visita.class).getResultList();
    }

    @Override
    public void save(Session session, Visita visita) {
        session.persist(visita);
    }

    @Override
    public void delete(Session session, Visita visita) {
        session.remove(visita);
    }
}
