package org.example.repositories;

import org.example.models.Visita;
import org.hibernate.Session;

import java.math.BigDecimal;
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

    /**
     * Visitas con importe mayor que el indicado, de mayor a menor importe,
     * cargando también la mascota de cada una.
     */
    public List<Visita> findCaras(Session session, BigDecimal importeMinimo) {
        return session.createQuery(
                        "SELECT v FROM Visita v JOIN FETCH v.mascota "
                                + "WHERE v.importe > :minimo ORDER BY v.importe DESC",
                        Visita.class)
                .setParameter("minimo", importeMinimo)
                .getResultList();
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
