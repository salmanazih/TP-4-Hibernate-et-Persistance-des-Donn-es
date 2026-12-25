package util;

import org.hibernate.Session;
import org.hibernate.Transaction;

import java.util.function.Function;

/**
 * Execute un bloc de travail dans une transaction Hibernate.
 * <p>
 * Factoriser ce squelette evite de recopier dans chaque DAO la meme sequence
 * ouvrir / commit / rollback / fermer, et garantit qu'aucune session ne fuit.
 */
public final class ExecuteurTransaction {

    /** Compteur de transactions ouvertes, utile pour la tracabilite des tests. */
    private static int ouvertes;
    private static int annulees;

    private ExecuteurTransaction() {
    }

    /**
     * Execute le travail fourni dans une transaction.
     *
     * @param travail fonction recevant la session ouverte
     * @param <R>     type du resultat
     * @return le resultat du travail
     * @throws RuntimeException si la transaction a ete annulee
     */
    public static <R> R executer(Function<Session, R> travail) {
        Transaction transaction = null;
        ouvertes++;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();
            R resultat = travail.apply(session);
            transaction.commit();
            return resultat;
        } catch (RuntimeException echec) {
            if (transaction != null && transaction.isActive()) {
                transaction.rollback();
                annulees++;
            }
            throw echec;
        }
    }

    /** @return le nombre de transactions ouvertes depuis le demarrage */
    public static int ouvertes() {
        return ouvertes;
    }

    /** @return le nombre de transactions annulees depuis le demarrage */
    public static int annulees() {
        return annulees;
    }

    /** Remet les compteurs a zero. */
    public static void reinitialiser() {
        ouvertes = 0;
        annulees = 0;
    }
}
