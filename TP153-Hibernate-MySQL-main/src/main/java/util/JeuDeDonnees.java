package util;

import entities.Machine;
import entities.Salle;
import services.MachineService;
import services.SalleService;

import java.util.List;

/**
 * Jeu de donnees de demonstration.
 * <p>
 * Le parc est construit de facon coherente : chaque salle a un usage, chaque
 * machine une reference unique. Le jeu reste volontairement modeste pour que la
 * base de demonstration puisse etre relue a l'oeil nu.
 */
public final class JeuDeDonnees {

    /** Code de la salle volontairement laissee vide, utile pour l'inventaire. */
    public static final String SALLE_VIDE = "S4";

    private JeuDeDonnees() {
    }

    /**
     * Remplit la base si elle est vide.
     *
     * @param salles   service des salles
     * @param machines service des machines
     * @return vrai si des donnees ont ete inserees
     */
    public static boolean alimenterSiVide(SalleService salles, MachineService machines) {
        if (salles.nombre() > 0) {
            return false;
        }
        alimenter(salles, machines);
        return true;
    }

    /**
     * Insere le parc de demonstration.
     *
     * @param salles   service des salles
     * @param machines service des machines
     */
    public static void alimenter(SalleService salles, MachineService machines) {
        Salle informatique = new Salle("S1", "Salle Informatique");
        Salle reseau = new Salle("S2", "Salle Reseau");
        Salle multimédia = new Salle("S3", "Salle Multimedias");
        Salle atelier = new Salle(SALLE_VIDE, "Atelier Technique");

        for (Salle salle : List.of(informatique, reseau, multimédia, atelier)) {
            salles.create(salle);
        }

        rattacher(machines, informatique, List.of(
                new Machine("M-101", "Dell"),
                new Machine("M-102", "Dell"),
                new Machine("M-103", "HP")));

        rattacher(machines, reseau, List.of(
                new Machine("M-201", "HP"),
                new Machine("M-202", "Cisco")));

        rattacher(machines, multimédia, List.of(
                new Machine("M-301", "Apple"),
                new Machine("M-302", "Apple"),
                new Machine("M-303", "Asus")));
    }

    private static void rattacher(MachineService machines, Salle salle, List<Machine> parc) {
        for (Machine machine : parc) {
            machine.setSalle(salle);
            machines.create(machine);
        }
    }
}
