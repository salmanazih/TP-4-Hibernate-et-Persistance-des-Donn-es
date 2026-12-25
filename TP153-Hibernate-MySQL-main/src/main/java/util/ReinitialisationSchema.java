package util;

import org.hibernate.Session;

/**
 * Remise a zero du schema avant une demonstration.
 * <p>
 * Sans cela, relancer le scenario empile les donnees et les compteurs affiches
 * changent a chaque execution. La purge vide les tables dans l'ordre des
 * dependances, puis laisse Hibernate recreer la structure au prochain demarrage.
 */
public final class ReinitialisationSchema {

    private ReinitialisationSchema() {
    }

    /**
     * Vide les tables du domaine et remet les compteurs d'identifiants a zero.
     */
    public static void vider() {
        ExecuteurTransaction.executer(session -> {
            session.createNativeQuery("delete from machines").executeUpdate();
            session.createNativeQuery("delete from salles").executeUpdate();
            return null;
        });
        ExecuteurTransaction.executer(session -> {
            session.createNativeQuery("alter table machines auto_increment = 1").executeUpdate();
            session.createNativeQuery("alter table salles auto_increment = 1").executeUpdate();
            return null;
        });
    }

    /**
     * Indique si le schema contient deja des salles.
     *
     * @param session session ouverte
     * @return vrai si au moins une salle existe
     */
    public static boolean contientDesSalles(Session session) {
        Number compte = (Number) session.createNativeQuery("select count(*) from salles")
                .uniqueResult();
        return compte.longValue() > 0;
    }
}
