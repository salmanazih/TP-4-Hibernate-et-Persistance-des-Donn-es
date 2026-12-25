package tests;

import entities.Machine;
import entities.Salle;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import services.MachineService;
import services.SalleService;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Verifie le mapping des deux entites et de leur association.
 */
@DisplayName("Mapping des entites")
class EntitesMappingTest {

    private SalleService salles;
    private MachineService machines;

    @BeforeEach
    void preparer() {
        SupportPersistance.ServicesParc parc = SupportPersistance.parcNeuf();
        salles = parc.salles();
        machines = parc.machines();
    }

    @Test
    @DisplayName("une salle recoit un identifiant genere")
    void identifiantGenere() {
        Salle salle = new Salle("S40", "Salle Mapping");
        salles.create(salle);
        assertTrue(salle.getId() > 0, "GenerationType.IDENTITY doit remplir la cle");
    }

    @Test
    @DisplayName("les quatre salles du jeu de donnees sont persistees")
    void quatreSalles() {
        assertEquals(4L, salles.nombre());
    }

    @Test
    @DisplayName("les huit machines du jeu de donnees sont persistees")
    void huitMachines() {
        assertEquals(8L, machines.nombre());
    }

    @Test
    @DisplayName("le libelle d'une salle survit a un aller-retour en base")
    void libellePersiste() {
        Salle salle = salles.parCode("S1");
        assertEquals("Salle Informatique", salle.getLibelle());
    }

    @Test
    @DisplayName("la salle d'une machine est atteignable depuis la base")
    void salleAtteignable() {
        Machine machine = machines.parPrefixe("M-20").get(0);
        assertNotNull(machine);
        Salle salle = machine.getSalle();
        assertNotNull(salle);
        assertEquals("S2", salle.getCode());
    }

    @Test
    @DisplayName("les codes des salles sont uniques en base")
    void codesUniques() {
        assertEquals(4, salles.getAll().stream()
                .map(Salle::getCode).distinct().count());
    }

    @Test
    @DisplayName("les references des machines sont uniques en base")
    void referencesUniques() {
        assertEquals(8, machines.getAll().stream()
                .map(Machine::getRef).distinct().count());
    }

    @Test
    @DisplayName("la suppression d'une machine ne touche pas sa salle")
    void suppressionMachineSansEffetSurSalle() {
        Machine machine = machines.parPrefixe("M-10").get(0);
        String codeSalle = machine.getSalle().getCode();

        assertTrue(machines.delete(machine));
        assertEquals(codeSalle, salles.parCode(codeSalle).getCode());
        assertEquals(4L, salles.nombre(), "la salle reste, seule la machine disparait");
    }
}
