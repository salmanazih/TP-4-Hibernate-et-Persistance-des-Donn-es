package dao;

import entities.Salle;
import org.hibernate.query.Query;
import util.HibernateUtil;

import java.util.List;

/**
 * Persistance des salles.
 * <p>
 * En plus du CRUD herite, ce DAO expose les recherches propres au domaine :
 * retrouver une salle par son code et charger son parc de machines en une seule
 * requete pour eviter le phenomene N+1.
 */
public class SalleDao extends AbstractDao<Salle> {

    public SalleDao() {
        super(Salle.class);
    }

    @Override
    protected int identifiantDe(Salle salle) {
        return salle.getId();
    }

    /**
     * Recherche une salle par son code fonctionnel.
     *
     * @param code code de la salle
     * @return la salle trouvee, ou null
     */
    public Salle findByCode(String code) {
        try (var session = HibernateUtil.getSessionFactory().openSession()) {
            Query<Salle> requete = session.createQuery(
                    "from Salle s where upper(s.code) = upper(:code)", Salle.class);
            requete.setParameter("code", code);
            return requete.uniqueResult();
        }
    }

    /**
     * Charge une salle et son parc de machines en une seule requete.
     *
     * @param id identifiant de la salle
     * @return la salle avec sa collection initialisee, ou null
     */
    public Salle chargerAvecMachines(int id) {
        try (var session = HibernateUtil.getSessionFactory().openSession()) {
            Query<Salle> requete = session.createQuery(
                    "select distinct s from Salle s left join fetch s.machines where s.id = :id",
                    Salle.class);
            requete.setParameter("id", id);
            return requete.uniqueResult();
        }
    }

    /**
     * Liste les salles dont le libelle contient le fragment fourni.
     *
     * @param fragment fragment recherche, insensible a la casse
     * @return les salles correspondantes
     */
    public List<Salle> rechercherParLibelle(String fragment) {
        try (var session = HibernateUtil.getSessionFactory().openSession()) {
            Query<Salle> requete = session.createQuery(
                    "from Salle s where lower(s.libelle) like lower(:fragment) order by s.code",
                    Salle.class);
            requete.setParameter("fragment", "%" + fragment + "%");
            return requete.list();
        }
    }

    /**
     * Liste les salles sans aucune machine rattachee.
     *
     * @return les salles vides
     */
    public List<Salle> sallesSansMachine() {
        try (var session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(
                    "from Salle s where s.machines is empty order by s.code", Salle.class).list();
        }
    }
}
