package tests;

import entities.Machine;
import entities.Salle;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.hibernate.Hibernate;
import services.SalleService;
import services.MachineService;
import util.ExecuteurTransaction;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Verifie la gestion transactionnelle et le comportement de l'association
 * One-to-Many, y compris la suppression en cascade.
 */
@DisplayName("Transactions et cascades")
class TransactionEtCascadeTest {

    private SalleService salles;
    private MachineService machines;

    @BeforeEach
    void preparer() {
        SupportPersistance.ServicesParc parc = SupportPersistance.parcNeuf();
        salles = parc.salles();
        machines = parc.machines();
        ExecuteurTransaction.reinitialiser();
    }

    @Test
    @DisplayName("chaque ecriture ouvre exactement une transaction")
    void uneTransactionParEcriture() {
        Salle salle = new Salle("S30", "Salle Comptabilite");
        salles.create(salle);
        assertEquals(1, ExecuteurTransaction.ouvertes());
        assertEquals(0, ExecuteurTransaction.annulees());
    }

    @Test
    @DisplayName("aucune transaction n'est annulee sur un parcours nominal")
    void aucuneAnnulationNominale() {
        machines.parMarque("Dell");
        salles.getAll();
        machines.getAll();
        assertEquals(0, ExecuteurTransaction.annulees());
    }

    @Test
    @DisplayName("une insertion refusee n'ouvre pas de transaction fantome")
    void insertionRefuseeSansTransactionFantome() {
        ExecuteurTransaction.reinitialiser();
        Salle sansCode = new Salle(null, "Sans code");
        assertFalse(salles.create(sansCode));
        assertEquals(0, ExecuteurTransaction.ouvertes(),
                "le refus metier intervient avant toute ecriture");
    }

    @Test
    @DisplayName("supprimer une salle supprime son parc par cascade")
    void suppressionEnCascade() {
        Salle reseau = salles.parCode("S2");
        int machinesAvant = (int) machines.nombre();
        int parc = machines.parcDe(reseau).size();
        assertEquals(2, parc);

        assertTrue(salles.delete(reseau));

        assertEquals(machinesAvant - parc, machines.nombre(),
                "les machines de la salle doivent disparaitre");
        assertTrue(machines.parMarque("Cisco").isEmpty());
    }

    @Test
    @DisplayName("la collection de machines est paresseuse par defaut")
    void collectionParesseuse() {
        Salle salle = salles.parCode("S1");
        assertFalse(Hibernate.isInitialized(salle.getMachines()),
                "la collection ne doit pas etre chargee sans demande explicite");
    }

    @Test
    @DisplayName("le chargement explicite initialise la collection")
    void chargementExplicite() {
        Salle salle = salles.avecSonParc(salles.parCode("S1").getId());
        assertTrue(Hibernate.isInitialized(salle.getMachines()));
        assertEquals(3, salle.getMachines().size());
    }

    @Test
    @DisplayName("les deux cotes de l'association restent coherents")
    void coherenceDesDeuxCotes() {
        Salle salle = salles.avecSonParc(salles.parCode("S4").getId());
        Machine machine = new Machine("M-950", "Fujitsu");

        salle.ajouterMachine(machine);
        assertEquals(salle, machine.getSalle());
        assertEquals(1, salle.getMachines().size());

        salle.retirerMachine(machine);
        assertEquals(null, machine.getSalle());
        assertTrue(salle.getMachines().isEmpty());
    }

    @Test
    @DisplayName("une machine nouvellement creee reste relisible")
    void machineRelisible() {
        Salle salle = salles.parCode("S4");
        Machine machine = new Machine("M-951", "Fujitsu");
        machine.setSalle(salle);

        assertTrue(machines.create(machine));
        Machine relue = machines.getById(machine.getId());

        assertNotNull(relue);
        assertEquals("M-951", relue.getRef());
        assertEquals("S4", relue.getSalle().getCode());
    }
}
