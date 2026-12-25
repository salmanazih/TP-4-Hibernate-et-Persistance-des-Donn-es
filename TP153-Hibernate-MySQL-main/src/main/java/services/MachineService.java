package services;

import dao.IDao;
import dao.MachineDao;
import entities.Machine;
import entities.Salle;

import java.util.List;

/**
 * Regles de gestion du parc de machines.
 * <p>
 * En plus du CRUD, le service verifie qu'une machine est toujours rattachee a une
 * salle : une machine orpheline n'a pas de sens dans ce domaine.
 */
public class MachineService implements IDao<Machine> {

    private final MachineDao dao;

    public MachineService() {
        this.dao = new MachineDao();
    }

    /**
     * @param dao DAO a utiliser, injectable pour les tests
     */
    public MachineService(MachineDao dao) {
        this.dao = dao;
    }

    @Override
    public boolean create(Machine machine) {
        if (machine == null) {
            return false;
        }
        if (machine.getRef() == null || machine.getRef().isBlank()) {
            System.err.println("Refus : la reference de la machine est obligatoire");
            return false;
        }
        if (machine.getSalle() == null) {
            System.err.println("Refus : une machine doit appartenir a une salle");
            return false;
        }
        return dao.create(machine);
    }

    @Override
    public boolean delete(Machine machine) {
        return dao.delete(machine);
    }

    @Override
    public boolean update(Machine machine) {
        return dao.update(machine);
    }

    @Override
    public Machine getById(int id) {
        return dao.getById(id);
    }

    @Override
    public List<Machine> getAll() {
        return dao.getAll();
    }

    /**
     * Recherche les machines d'une marque.
     *
     * @param marque marque recherchee
     * @return les machines correspondantes
     */
    public List<Machine> parMarque(String marque) {
        return dao.findByMarque(marque);
    }

    /**
     * Liste le parc d'une salle.
     *
     * @param salle salle concernee
     * @return les machines rattachees
     */
    public List<Machine> parcDe(Salle salle) {
        if (salle == null) {
            return List.of();
        }
        return dao.findBySalle(salle.getId());
    }

    /**
     * Repartit les machines par marque.
     *
     * @return les couples marque / effectif
     */
    public List<Object[]> repartitionParMarque() {
        return dao.effectifParMarque();
    }

    /**
     * Recherche les machines dont la reference commence par le prefixe.
     *
     * @param prefixe debut de reference
     * @return les machines correspondantes
     */
    public List<Machine> parPrefixe(String prefixe) {
        return dao.parPrefixeDeReference(prefixe);
    }

    /** @return le nombre total de machines enregistrees */
    public long nombre() {
        return dao.compter();
    }
}
