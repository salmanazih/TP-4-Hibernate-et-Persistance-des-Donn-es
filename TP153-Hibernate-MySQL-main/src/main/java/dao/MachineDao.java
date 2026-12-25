package dao;

import entities.Machine;
import org.hibernate.query.Query;
import util.HibernateUtil;

import java.util.List;

/**
 * Persistance des machines.
 * <p>
 * Le TP demande la recherche par marque ; ce DAO ajoute deux requetes utiles au
 * domaine : le parc d'une salle et le denombrement par marque.
 */
public class MachineDao extends AbstractDao<Machine> {

    public MachineDao() {
        super(Machine.class);
    }

    @Override
    protected int identifiantDe(Machine machine) {
        return machine.getId();
    }

    /**
     * Recherche les machines d'une marque donnee.
     *
     * @param marque marque recherchee, insensible a la casse
     * @return les machines correspondantes, triees par reference
     */
    public List<Machine> findByMarque(String marque) {
        try (var session = HibernateUtil.getSessionFactory().openSession()) {
            Query<Machine> requete = session.createQuery(
                    "from Machine m where lower(m.marque) = lower(:marque) order by m.ref",
                    Machine.class);
            requete.setParameter("marque", marque);
            return requete.list();
        }
    }

    /**
     * Liste les machines rattachees a une salle.
     *
     * @param salleId identifiant de la salle
     * @return les machines de la salle
     */
    public List<Machine> findBySalle(int salleId) {
        try (var session = HibernateUtil.getSessionFactory().openSession()) {
            Query<Machine> requete = session.createQuery(
                    "from Machine m where m.salle.id = :salleId order by m.ref", Machine.class);
            requete.setParameter("salleId", salleId);
            return requete.list();
        }
    }

    /**
     * Compte les machines par marque.
     *
     * @return une liste de couples marque / effectif, triee par effectif decroissant
     */
    public List<Object[]> effectifParMarque() {
        try (var session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(
                    "select m.marque, count(m) from Machine m group by m.marque "
                            + "order by count(m) desc, m.marque", Object[].class).list();
        }
    }

    /**
     * Recherche les machines dont la reference commence par le prefixe fourni.
     *
     * @param prefixe debut de reference
     * @return les machines correspondantes
     */
    public List<Machine> parPrefixeDeReference(String prefixe) {
        try (var session = HibernateUtil.getSessionFactory().openSession()) {
            Query<Machine> requete = session.createQuery(
                    "from Machine m where m.ref like :prefixe order by m.ref", Machine.class);
            requete.setParameter("prefixe", prefixe + "%");
            return requete.list();
        }
    }
}
