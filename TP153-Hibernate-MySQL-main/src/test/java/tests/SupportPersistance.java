package tests;

import services.MachineService;
import services.SalleService;
import util.JeuDeDonnees;
import util.ReinitialisationSchema;

/**
 * Outils partages par les classes de test.
 * <p>
 * Chaque test part d'une base vide et d'un parc neuf : c'est la seule facon de
 * garantir que les contraintes d'unicite (code de salle, reference de machine)
 * ne dependent pas de l'ordre d'execution.
 */
final class SupportPersistance {

    private SupportPersistance() {
    }

    /**
     * Vide la base puis reinsere le parc de demonstration.
     *
     * @return les deux services prets a l'emploi
     */
    static ServicesParc parcNeuf() {
        SalleService salles = new SalleService();
        MachineService machines = new MachineService();
        ReinitialisationSchema.vider();
        JeuDeDonnees.alimenter(salles, machines);
        return new ServicesParc(salles, machines);
    }

    /**
     * Vide la base sans rien reinserer.
     *
     * @return les deux services prets a l'emploi
     */
    static ServicesParc baseVide() {
        SalleService salles = new SalleService();
        MachineService machines = new MachineService();
        ReinitialisationSchema.vider();
        return new ServicesParc(salles, machines);
    }

    /** Couple de services transmis aux tests. */
    static final class ServicesParc {

        private final SalleService salles;
        private final MachineService machines;

        ServicesParc(SalleService salles, MachineService machines) {
            this.salles = salles;
            this.machines = machines;
        }

        SalleService salles() {
            return salles;
        }

        MachineService machines() {
            return machines;
        }
    }
}
