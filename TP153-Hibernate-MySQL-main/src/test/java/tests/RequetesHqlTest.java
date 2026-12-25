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
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Verifie les requetes HQL ajoutees aux DAO, en particulier celle demandee a
 * l'etape 10 : la recherche des machines par marque.
 */
@DisplayName("Requetes HQL")
class RequetesHqlTest {

    private SalleService salles;
    private MachineService machines;

    @BeforeEach
    void preparer() {
        SupportPersistance.ServicesParc parc = SupportPersistance.parcNeuf();
        salles = parc.salles();
        machines = parc.machines();
    }

    @Test
    @DisplayName("findByMarque isole les machines d'une marque")
    void rechercheParMarque() {
        List<Machine> dell = machines.parMarque("Dell");
        assertEquals(2, dell.size());
        dell.forEach(machine -> assertEquals("Dell", machine.getMarque()));
    }

    @Test
    @DisplayName("la recherche par marque ignore la casse")
    void rechercheParMarqueInsensibleALaCasse() {
        assertEquals(2, machines.parMarque("dell").size());
        assertEquals(2, machines.parMarque("DELL").size());
    }

    @Test
    @DisplayName("une marque inconnue ne renvoie rien")
    void marqueInconnue() {
        assertTrue(machines.parMarque("Toshiba").isEmpty());
    }

    @Test
    @DisplayName("la repartition par marque est triee par effectif")
    void repartitionParMarque() {
        List<Object[]> repartition = machines.repartitionParMarque();
        assertEquals(5, repartition.size(), "cinq marques differentes dans le parc");

        long premier = ((Number) repartition.get(0)[1]).longValue();
        long dernier = ((Number) repartition.get(repartition.size() - 1)[1]).longValue();
        assertTrue(premier >= dernier, "l'ordre doit etre decroissant");
        assertEquals(2L, premier);
    }

    @Test
    @DisplayName("la recherche par prefixe de reference fonctionne")
    void rechercheParPrefixe() {
        List<Machine> trouvees = machines.parPrefixe("M-30");
        assertEquals(3, trouvees.size());
        trouvees.forEach(machine -> assertTrue(machine.getRef().startsWith("M-30")));
    }

    @Test
    @DisplayName("le chargement du parc evite les requetes N+1")
    void chargementEnUneRequete() {
        Salle salle = salles.parCode("S1");
        Salle chargee = salles.avecSonParc(salle.getId());

        assertEquals(3, chargee.getMachines().size());
        chargee.getMachines().forEach(machine -> assertEquals("S1", machine.getSalle().getCode()));
    }

    @Test
    @DisplayName("la recherche par code de salle est insensible a la casse")
    void rechercheSalleParCode() {
        assertEquals("S1", salles.parCode("s1").getCode());
        assertEquals("S2", salles.parCode("s2").getCode());
    }

    @Test
    @DisplayName("les salles vides sont listees par HQL")
    void sallesVides() {
        List<Salle> vides = salles.inoccupees();
        assertEquals(1, vides.size());
        assertEquals("S4", vides.get(0).getCode());
    }
}
