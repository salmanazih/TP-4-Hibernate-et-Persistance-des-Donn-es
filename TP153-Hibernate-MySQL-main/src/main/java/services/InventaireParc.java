package services;

import dao.MachineDao;
import dao.SalleDao;
import entities.Machine;
import entities.Salle;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Inventaire consolide du parc informatique.
 * <p>
 * Le TP s'arrete aux operations CRUD prises une par une. En pratique, un
 * responsable veut une vue d'ensemble : combien de machines, combien de salles,
 * quelle est la salle la plus chargee et quelles salles sont vides. Cette classe
 * assemble ces informations a partir des deux services existants, sans ajouter
 * une ligne de persistance.
 */
public class InventaireParc {

    /** Ligne de synthese d'une salle dans l'inventaire. */
    public static final class LigneInventaire {

        private final Salle salle;
        private final int effectif;
        private final List<String> marques;

        LigneInventaire(Salle salle, int effectif, List<String> marques) {
            this.salle = salle;
            this.effectif = effectif;
            this.marques = List.copyOf(marques);
        }

        public Salle salle() {
            return salle;
        }

        public int effectif() {
            return effectif;
        }

        public List<String> marques() {
            return marques;
        }

        /** @return vrai si la salle ne contient aucune machine */
        public boolean estVide() {
            return effectif == 0;
        }
    }

    private final SalleDao salleDao;
    private final MachineDao machineDao;

    public InventaireParc() {
        this(new SalleDao(), new MachineDao());
    }

    /**
     * @param salleDao   DAO des salles
     * @param machineDao DAO des machines
     */
    public InventaireParc(SalleDao salleDao, MachineDao machineDao) {
        this.salleDao = salleDao;
        this.machineDao = machineDao;
    }

    /**
     * Construit une ligne par salle, dans l'ordre des codes.
     *
     * @return l'inventaire complet
     */
    public List<LigneInventaire> inventorier() {
        List<LigneInventaire> lignes = new ArrayList<>();
        for (Salle salle : salleDao.getAll()) {
            List<Machine> parc = machineDao.findBySalle(salle.getId());
            List<String> marques = parc.stream().map(Machine::getMarque).distinct().sorted().toList();
            lignes.add(new LigneInventaire(salle, parc.size(), marques));
        }
        lignes.sort((gauche, droite) -> gauche.salle().getCode().compareTo(droite.salle().getCode()));
        return lignes;
    }

    /**
     * Identifie la salle la mieux equipee.
     *
     * @return la salle la plus chargee, ou null si le parc est vide
     */
    public LigneInventaire salleLaPlusEquipee() {
        LigneInventaire meilleure = null;
        for (LigneInventaire ligne : inventorier()) {
            if (meilleure == null || ligne.effectif() > meilleure.effectif()) {
                meilleure = ligne;
            }
        }
        return meilleure == null || meilleure.estVide() ? null : meilleure;
    }

    /**
     * Regroupe les effectifs par marque, toutes salles confondues.
     *
     * @return un dictionnaire marque vers effectif, trie par effectif decroissant
     */
    public Map<String, Long> effectifsParMarque() {
        Map<String, Long> effectifs = new LinkedHashMap<>();
        for (Object[] ligne : machineDao.effectifParMarque()) {
            effectifs.put((String) ligne[0], ((Number) ligne[1]).longValue());
        }
        return effectifs;
    }

    /**
     * Calcule le taux d'occupation : salles contenant au moins une machine
     * rapportees au nombre total de salles.
     *
     * @return un pourcentage entre 0 et 100, ou 0 si aucune salle n'existe
     */
    public double tauxOccupation() {
        List<LigneInventaire> lignes = inventorier();
        if (lignes.isEmpty()) {
            return 0.0;
        }
        long occupees = lignes.stream().filter(ligne -> !ligne.estVide()).count();
        return 100.0 * occupees / lignes.size();
    }

    /**
     * Supprime les salles qui ne contiennent aucune machine.
     * <p>
     * L'operation est volontairement prudente : seules les salles reellement
     * vides sont retirees, et le nombre de suppressions est retourne pour etre
     * journalise par l'appelant.
     *
     * @return le nombre de salles effectivement supprimees
     */
    public int purgerSallesVides() {
        int supprimees = 0;
        for (Salle salle : salleDao.sallesSansMachine()) {
            if (salleDao.delete(salle)) {
                supprimees++;
            }
        }
        return supprimees;
    }
}
