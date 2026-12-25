package tests;

import entities.Machine;
import entities.Salle;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import services.MachineService;
import services.SalleService;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Verifie le CRUD des machines et la relation Many-to-One vers la salle.
 */
@DisplayName("CRUD des machines")
class MachineServiceTest {

    private SalleService salles;
    private MachineService machines;

    @BeforeEach
    void preparer() {
        SupportPersistance.ServicesParc parc = SupportPersistance.parcNeuf();
        salles = parc.salles();
        machines = parc.machines();
    }

    @Test
    @DisplayName("une machine rattachee a une salle est creee")
    void creationAvecSalle() {
        Salle salle = salles.parCode("S1");
        Machine machine = new Machine("M-901", "Lenovo");
        machine.setSalle(salle);

        assertTrue(machines.create(machine));
        assertTrue(machine.getId() > 0);
    }

    @Test
    @DisplayName("une machine sans salle est refusee")
    void salleObligatoire() {
        Machine orpheline = new Machine("M-902", "Lenovo");
        assertFalse(machines.create(orpheline),
                "une machine doit appartenir a une salle");
    }

    @Test
    @DisplayName("une machine sans reference est refusee")
    void referenceObligatoire() {
        Machine sansRef = new Machine("", "Lenovo");
        sansRef.setSalle(salles.parCode("S1"));
        assertFalse(machines.create(sansRef));
    }

    @Test
    @DisplayName("la relecture restitue la machine et sa salle")
    void relecture() {
        Machine machine = machines.parMarque("Dell").get(0);
        Machine relue = machines.getById(machine.getId());

        assertNotNull(relue);
        assertEquals("Dell", relue.getMarque());
        assertNotNull(relue.getSalle(), "la salle doit etre atteignable");
        assertEquals("S1", relue.getSalle().getCode());
    }

    @Test
    @DisplayName("la mise a jour change la marque persistee")
    void miseAJour() {
        Machine machine = machines.parMarque("Cisco").get(0);
        machine.setMarque("Cisco Systems");

        assertTrue(machines.update(machine));
        assertEquals("Cisco Systems", machines.getById(machine.getId()).getMarque());
    }

    @Test
    @DisplayName("la suppression retire la machine de la base")
    void suppression() {
        Machine machine = machines.parMarque("Asus").get(0);
        int identifiant = machine.getId();

        assertTrue(machines.delete(machine));
        assertNull(machines.getById(identifiant));
    }

    @Test
    @DisplayName("une reference deja utilisee est rejetee par la base")
    void referenceUnique() {
        Machine doublon = new Machine("M-101", "Autre");
        doublon.setSalle(salles.parCode("S2"));

        assertFalse(machines.create(doublon), "la reference M-101 existe deja");
    }

    @Test
    @DisplayName("getAll retourne tout le parc")
    void lectureComplete() {
        List<Machine> toutes = machines.getAll();
        assertEquals(8, toutes.size());
    }

    @Test
    @DisplayName("le parc d'une salle est filtre correctement")
    void parcDUneSalle() {
        Salle salle = salles.parCode("S3");
        List<Machine> parc = machines.parcDe(salle);
        assertEquals(3, parc.size());
        parc.forEach(machine -> assertEquals("S3", machine.getSalle().getCode()));
    }

    @Test
    @DisplayName("le parc d'une salle nulle est vide")
    void parcDeRien() {
        assertTrue(machines.parcDe(null).isEmpty());
    }
}
