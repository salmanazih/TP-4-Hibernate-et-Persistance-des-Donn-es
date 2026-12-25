package services;

import dao.IDao;
import dao.SalleDao;
import entities.Salle;

import java.util.List;

/**
 * Regles de gestion des salles.
 * <p>
 * Le service ne fait pas que deleguer : il porte les controles de coherence qui
 * n'ont pas leur place dans la couche de persistance, comme l'unicite du code.
 */
public class SalleService implements IDao<Salle> {

    private final SalleDao dao;

    public SalleService() {
        this.dao = new SalleDao();
    }

    /**
     * @param dao DAO a utiliser, injectable pour les tests
     */
    public SalleService(SalleDao dao) {
        this.dao = dao;
    }

    @Override
    public boolean create(Salle salle) {
        if (salle == null) {
            return false;
        }
        if (salle.getCode() == null || salle.getCode().isBlank()) {
            System.err.println("Refus : le code de la salle est obligatoire");
            return false;
        }
        if (dao.findByCode(salle.getCode()) != null) {
            System.err.println("Refus : le code " + salle.getCode() + " est deja attribue");
            return false;
        }
        return dao.create(salle);
    }

    @Override
    public boolean delete(Salle salle) {
        return dao.delete(salle);
    }

    @Override
    public boolean update(Salle salle) {
        return dao.update(salle);
    }

    @Override
    public Salle getById(int id) {
        return dao.getById(id);
    }

    @Override
    public List<Salle> getAll() {
        return dao.getAll();
    }

    /**
     * Recherche une salle par son code.
     *
     * @param code code recherche
     * @return la salle trouvee, ou null
     */
    public Salle parCode(String code) {
        return dao.findByCode(code);
    }

    /**
     * Charge une salle avec son parc de machines.
     *
     * @param id identifiant de la salle
     * @return la salle et ses machines
     */
    public Salle avecSonParc(int id) {
        return dao.chargerAvecMachines(id);
    }

    /**
     * Liste les salles dont le libelle contient le fragment fourni.
     *
     * @param fragment fragment recherche
     * @return les salles correspondantes
     */
    public List<Salle> rechercher(String fragment) {
        return dao.rechercherParLibelle(fragment);
    }

    /**
     * Liste les salles inoccupees.
     *
     * @return les salles sans machine
     */
    public List<Salle> inoccupees() {
        return dao.sallesSansMachine();
    }

    /** @return le nombre total de salles enregistrees */
    public long nombre() {
        return dao.compter();
    }
}
