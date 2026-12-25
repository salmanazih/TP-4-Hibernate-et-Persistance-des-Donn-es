package dao;

import util.ExecuteurTransaction;
import util.HibernateUtil;

import java.util.List;

/**
 * Squelette commun aux DAO bases sur Hibernate.
 * <p>
 * Les cinq operations du contrat ne different d'une entite a l'autre que par la
 * classe visee : les factoriser ici evite de recopier la meme gestion de
 * transaction dans chaque DAO, tout en laissant chaque sous-classe libre
 * d'ajouter ses propres requetes HQL.
 *
 * @param <T> type d'entite gere
 */
public abstract class AbstractDao<T> implements IDao<T> {

    private final Class<T> typeEntite;

    /**
     * @param typeEntite classe concrete de l'entite geree
     */
    protected AbstractDao(Class<T> typeEntite) {
        this.typeEntite = typeEntite;
    }

    /** @return la classe de l'entite geree */
    protected Class<T> typeEntite() {
        return typeEntite;
    }

    /**
     * Extrait la cle primaire d'une entite.
     *
     * @param entite entite a identifier
     * @return la valeur de la cle
     */
    protected abstract int identifiantDe(T entite);

    @Override
    public boolean create(T entite) {
        if (entite == null) {
            return false;
        }
        try {
            ExecuteurTransaction.executer(session -> {
                session.save(entite);
                return null;
            });
            return true;
        } catch (RuntimeException echec) {
            System.err.println("Insertion refusee pour " + entite + " : " + echec.getMessage());
            return false;
        }
    }

    @Override
    public boolean delete(T entite) {
        if (entite == null) {
            return false;
        }
        try {
            int identifiant = identifiantDe(entite);
            ExecuteurTransaction.executer(session -> {
                T geree = session.get(typeEntite, identifiant);
                if (geree != null) {
                    session.delete(geree);
                }
                return null;
            });
            return true;
        } catch (RuntimeException echec) {
            System.err.println("Suppression refusee pour " + entite + " : " + echec.getMessage());
            return false;
        }
    }

    @Override
    public boolean update(T entite) {
        if (entite == null) {
            return false;
        }
        try {
            ExecuteurTransaction.executer(session -> {
                session.update(session.contains(entite) ? entite : session.merge(entite));
                return null;
            });
            return true;
        } catch (RuntimeException echec) {
            System.err.println("Mise a jour refusee pour " + entite + " : " + echec.getMessage());
            return false;
        }
    }
    @Override
    public T getById(int id) {
        try (var session = HibernateUtil.getSessionFactory().openSession()) {
            return session.get(typeEntite, id);
        }
    }

    @Override
    public List<T> getAll() {
        try (var session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery("from " + typeEntite.getSimpleName(), typeEntite).list();
        }
    }

    /**
     * Compte les entites presentes en base.
     *
     * @return le nombre de lignes de la table
     */
    public long compter() {
        try (var session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery("select count(e) from " + typeEntite.getSimpleName() + " e",
                    Long.class).getSingleResult();
        }
    }
}
