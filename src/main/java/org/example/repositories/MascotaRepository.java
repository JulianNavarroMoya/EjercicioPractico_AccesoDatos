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

    /**
     * Busca una mascota cargando también todas sus visitas.
     * Así se puede usar la ficha fuera de la sesión sin LazyInitializationException.
     */
    public Mascota findByIdConVisitas(Session session, Integer id) {
        List<Mascota> mascotas = session.createQuery(
                        "SELECT m FROM Mascota m LEFT JOIN FETCH m.visitas WHERE m.id = :id",
                        Mascota.class)
                .setParameter("id", id)
                .getResultList();

        if (mascotas.isEmpty()) {
            return null;
        }
        return mascotas.get(0);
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
