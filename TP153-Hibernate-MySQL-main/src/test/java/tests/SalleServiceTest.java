package tests;

import entities.Salle;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import services.SalleService;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Verifie les operations CRUD sur l'entite Salle, comme demande a l'etape 9.
 */
@DisplayName("CRUD des salles")
class SalleServiceTest {

    private SalleService service;

    @BeforeEach
    void preparer() {
        service = SupportPersistance.parcNeuf().salles();
    }

    @Test
    @DisplayName("la creation d'une salle aboutit")
    void creationReussie() {
        Salle salle = new Salle("S20", "Salle Systemes");
        boolean resultat = service.create(salle);
        assertTrue(resultat, "La creation de la salle doit reussir");
        assertTrue(salle.getId() > 0, "l'identifiant genere doit etre reporte");
    }

    @Test
    @DisplayName("la salle creee est relue par son identifiant")
    void relectureParIdentifiant() {
        Salle salle = new Salle("S21", "Salle Bureautique");
        service.create(salle);

        Salle relue = service.getById(salle.getId());
        assertNotNull(relue);
        assertEquals("S21", relue.getCode());
        assertEquals("Salle Bureautique", relue.getLibelle());
    }

    @Test
    @DisplayName("un code de salle deja utilise est refuse")
    void codeUnique() {
        Salle premiere = new Salle("S22", "Premiere");
        assertTrue(service.create(premiere));

        Salle seconde = new Salle("S22", "Seconde");
        assertFalse(service.create(seconde), "le code S22 est deja pris");
    }

    @Test
    @DisplayName("une salle sans code est refusee")
    void codeObligatoire() {
        assertFalse(service.create(new Salle("", "Sans code")));
        assertFalse(service.create(new Salle(null, "Sans code")));
    }

    @Test
    @DisplayName("la mise a jour modifie le libelle persiste")
    void miseAJour() {
        Salle salle = service.parCode("S1");
        salle.setLibelle("Salle Informatique Renovee");

        assertTrue(service.update(salle));
        assertEquals("Salle Informatique Renovee", service.getById(salle.getId()).getLibelle());
    }

    @Test
    @DisplayName("la suppression retire la salle de la base")
    void suppression() {
        Salle salle = new Salle("S23", "Salle Temporaire");
        service.create(salle);
        int identifiant = salle.getId();

        assertTrue(service.delete(salle));
        assertNull(service.getById(identifiant));
    }

    @Test
    @DisplayName("getAll retourne toutes les salles du parc")
    void lectureComplete() {
        List<Salle> toutes = service.getAll();
        assertEquals(4, toutes.size(), "le parc de demonstration compte quatre salles");
    }

    @Test
    @DisplayName("la recherche par libelle est insensible a la casse")
    void rechercheParLibelle() {
        List<Salle> trouvees = service.rechercher("informatique");
        assertEquals(1, trouvees.size());
        assertEquals("S1", trouvees.get(0).getCode());
    }

    @Test
    @DisplayName("les salles inoccupees sont identifiees")
    void sallesInoccupees() {
        List<Salle> vides = service.inoccupees();
        assertEquals(1, vides.size());
        assertEquals("S4", vides.get(0).getCode());
    }

    @Test
    @DisplayName("le parc d'une salle est charge en une seule requete")
    void chargementDuParc() {
        Salle salle = service.parCode("S1");
        Salle chargee = service.avecSonParc(salle.getId());
        assertEquals(3, chargee.getMachines().size());
    }
}
