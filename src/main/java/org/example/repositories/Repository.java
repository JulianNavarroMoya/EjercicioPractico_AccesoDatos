package org.example.repositories;

import org.hibernate.Session;

import java.util.List;

/**
 * Interfaz genérica de acceso a datos con Hibernate.
 *
 * @param <T>  tipo de la entidad
 * @param <ID> tipo del id
 */
public interface Repository<T, ID> {

    /**
     * Busca una entidad por su id.
     */
    T findById(Session session, ID id);

    /**
     * Devuelve todas las entidades.
     */
    List<T> findAll(Session session);

    /**
     * Guarda una entidad nueva.
     */
    void save(Session session, T entidad);

    /**
     * Borra una entidad.
     */
    void delete(Session session, T entidad);
}
