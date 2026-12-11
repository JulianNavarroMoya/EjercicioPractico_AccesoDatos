package org.example;

import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;

/**
 * Crea una única SessionFactory para toda la aplicación.
 * Las credenciales se leen de las variables de entorno DB_USER y DB_PASSWORD.
 */
public final class SessionFactoryProvider {

    private static SessionFactory sessionFactory;

    private SessionFactoryProvider() {
    }

    /**
     * Devuelve la SessionFactory, creándola la primera vez.
     */
    public static SessionFactory getSessionFactory() {
        if (sessionFactory == null) {
            Configuration configuracion = new Configuration().configure();
            configuracion.setProperty("hibernate.connection.username", System.getenv("DB_USER"));
            configuracion.setProperty("hibernate.connection.password", System.getenv("DB_PASSWORD"));
            sessionFactory = configuracion.buildSessionFactory();
        }
        return sessionFactory;
    }
}
