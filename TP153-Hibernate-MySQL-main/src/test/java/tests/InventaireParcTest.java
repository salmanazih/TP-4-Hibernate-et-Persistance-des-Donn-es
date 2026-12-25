package tests;

import entities.Machine;
import entities.Salle;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import services.InventaireParc;
import services.MachineService;
import services.SalleService;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Verifie l'apport personnel : l'inventaire consolide et la purge des salles
 * vides.
 */
@DisplayName("Inventaire du parc et purge")
class InventaireParcTest {

    private SalleService salles;
    private MachineService machines;
    private InventaireParc inventaire;

    @BeforeEach
    void preparer() {
        SupportPersistance.ServicesParc parc = SupportPersistance.parcNeuf();
        salles = parc.salles();
        machines = parc.machines();
        inventaire = new InventaireParc();
    }

    @Test
    @DisplayName("l'inventaire compte une ligne par salle")
    void uneLigneParSalle() {
        List<InventaireParc.LigneInventaire> lignes = inventaire.inventorier();
        assertEquals(4, lignes.size());
        assertEquals(List.of("S1", "S2", "S3", "S4"),
                lignes.stream().map(ligne -> ligne.salle().getCode()).toList());
    }

    @Test
    @DisplayName("chaque ligne porte l'effectif reel de la salle")
    void effectifsParSalle() {
        Map<String, Integer> effectifs = new java.util.LinkedHashMap<>();
        inventaire.inventorier().forEach(ligne -> effectifs.put(ligne.salle().getCode(), ligne.effectif()));

        assertEquals(3, effectifs.get("S1"));
        assertEquals(2, effectifs.get("S2"));
        assertEquals(3, effectifs.get("S3"));
        assertEquals(0, effectifs.get("S4"));
    }

    @Test
    @DisplayName("la salle vide est signalee comme telle")
    void salleVideDetectee() {
        InventaireParc.LigneInventaire atelier = inventaire.inventorier().stream()
                .filter(ligne -> "S4".equals(ligne.salle().getCode()))
                .findFirst()
                .orElseThrow();
        assertTrue(atelier.estVide());
        assertTrue(atelier.marques().isEmpty());
    }

    @Test
    @DisplayName("les marques presentes sont listees sans doublon")
    void marquesSansDoublon() {
        InventaireParc.LigneInventaire informatique = inventaire.inventorier().get(0);
        assertEquals(List.of("Dell", "HP"), informatique.marques());
    }

    @Test
    @DisplayName("la salle la mieux equipee est identifiee")
    void salleLaPlusEquipee() {
        InventaireParc.LigneInventaire meilleure = inventaire.salleLaPlusEquipee();
        assertNotNull(meilleure);
        assertEquals("S1", meilleure.salle().getCode());
        assertEquals(3, meilleure.effectif());
    }

    @Test
    @DisplayName("le taux d'occupation reflete les salles non vides")
    void tauxOccupation() {
        assertEquals(75.0, inventaire.tauxOccupation(), 0.01,
                "trois salles occupees sur quatre");
    }

    @Test
    @DisplayName("les effectifs par marque sont agreges")
    void effectifsParMarque() {
        Map<String, Long> effectifs = inventaire.effectifsParMarque();
        assertEquals(5, effectifs.size());
        assertEquals(2L, effectifs.get("Dell"));
        assertEquals(1L, effectifs.get("Cisco"));
    }

    @Test
    @DisplayName("la purge supprime uniquement les salles vides")
    void purgeDesSallesVides() {
        int supprimees = inventaire.purgerSallesVides();

        assertEquals(1, supprimees);
        assertEquals(3, salles.nombre());
        assertNull(salles.parCode("S4"));
        assertEquals(8, machines.nombre(), "aucune machine ne doit disparaitre");
    }

    @Test
    @DisplayName("la purge est sans effet quand toutes les salles sont occupees")
    void purgeSansCible() {
        assertEquals(1, inventaire.purgerSallesVides());
        assertEquals(0, inventaire.purgerSallesVides(), "plus rien a supprimer");
    }

    @Test
    @DisplayName("un parc sans salle ne produit pas d'inventaire")
    void inventaireVide() {
        SupportPersistance.baseVide();
        InventaireParc vide = new InventaireParc();

        assertTrue(vide.inventorier().isEmpty());
        assertNull(vide.salleLaPlusEquipee());
        assertEquals(0.0, vide.tauxOccupation(), 0.001);
    }
}
