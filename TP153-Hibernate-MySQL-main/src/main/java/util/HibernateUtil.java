package util;

import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;

/**
 * Point d'acces unique a la SessionFactory.
 * <p>
 * La fabrique est construite une seule fois, au premier appel, et reutilisee
 * pendant toute la duree de vie de l'application : c'est elle qui porte le pool
 * de connexions et les metadonnees de mapping.
 */
public final class HibernateUtil {

    private static final SessionFactory FABRIQUE = construire();

    private HibernateUtil() {
    }

    private static SessionFactory construire() {
        try {
            return new Configuration().configure().buildSessionFactory();
        } catch (Throwable echec) {
            System.err.println("Creation de la SessionFactory impossible : " + echec.getMessage());
            throw new ExceptionInInitializerError(echec);
        }
    }

    /**
     * @return la fabrique de sessions partagee
     */
    public static SessionFactory getSessionFactory() {
        return FABRIQUE;
    }

    /**
     * Ferme la fabrique et libere les connexions.
     */
    public static void arreter() {
        if (!FABRIQUE.isClosed()) {
            FABRIQUE.close();
        }
    }
}
