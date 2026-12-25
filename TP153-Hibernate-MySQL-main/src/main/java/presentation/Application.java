package presentation;

import entities.Machine;
import entities.Salle;
import services.InventaireParc;
import services.MachineService;
import services.SalleService;
import util.ExecuteurTransaction;
import util.HibernateUtil;
import util.JeuDeDonnees;
import util.ReinitialisationSchema;

import java.util.List;

/**
 * Scenario de demonstration du TP : du CRUD jusqu'a l'inventaire du parc.
 * <p>
 * Chaque etape affiche son propre resultat, ce qui permet de suivre la
 * progression sans relire le code source.
 */
public final class Application {

    private static final String LIGNE = "=".repeat(74);

    static {
        java.io.InputStream flux = Application.class.getClassLoader()
                .getResourceAsStream("logging.properties");
        if (flux != null) {
            try (java.io.InputStream aLire = flux) {
                java.util.logging.LogManager.getLogManager().readConfiguration(aLire);
            } catch (java.io.IOException e) {
                System.err.println("Configuration de journalisation ignoree : " + e.getMessage());
            }
        }
    }

    private Application() {
    }

    /**
     * @param args arguments ignores
     */
    public static void main(String[] args) {
        SalleService salles = new SalleService();
        MachineService machines = new MachineService();

        try {
            bandeau();
            preparer();
            etape1Creation(salles, machines);
            etape2Lecture(salles, machines);
            etape3MiseAJour(salles);
            etape4Hql(machines, salles);
            etape5Inventaire(salles, machines);
            etape6Purge(salles, machines);
            etape7Suppression(salles, machines);
            cloture();
        } finally {
            HibernateUtil.arreter();
        }
    }

    private static void bandeau() {
        System.out.println("+" + "-".repeat(72) + "+");
        System.out.println("| " + completer("TP 4 - HIBERNATE ET PERSISTANCE DES DONNEES") + " |");
        System.out.println("| " + completer("Architecture DAO generique, entites Salle et Machine") + " |");
        System.out.println("| " + completer("Hibernate 5.6 - MySQL 8 - JUnit 5 - JDK 17") + " |");
        System.out.println("| " + completer("realise par Qchiine Chaimaa") + " |");
        System.out.println("+" + "-".repeat(72) + "+");
    }

    private static String completer(String texte) {
        return texte + " ".repeat(Math.max(0, 71 - texte.length()));
    }

    private static void titre(int numero, String intitule) {
        System.out.println();
        System.out.println(LIGNE);
        System.out.println(" ETAPE " + numero + " - " + intitule);
        System.out.println(LIGNE);
    }

    private static void info(String message) {
        System.out.println("  " + message);
    }

    private static void preparer() {
        try {
            ReinitialisationSchema.vider();
            ExecuteurTransaction.reinitialiser();
        } catch (RuntimeException premiereExecution) {
            System.out.println("  (premiere execution : le schema vient d'etre cree)");
        }
    }

    private static void etape1Creation(SalleService salles, MachineService machines) {
        titre(1, "Creation du parc : 4 salles, 8 machines");

        boolean premierRemplissage = JeuDeDonnees.alimenterSiVide(salles, machines);
        info(premierRemplissage
                ? "jeu de donnees insere pour la premiere fois"
                : "base deja alimentee : aucune duplication");

        Tableau tableau = new Tableau("ENTITE", "LIGNES EN BASE");
        tableau.ligne("Salle", salles.nombre());
        tableau.ligne("Machine", machines.nombre());
        System.out.println(tableau.rendu());

        info("controle d'unicite : un second envoi du code S1 est refuse");
        Salle doublon = new Salle("S1", "Doublon");
        info("create(S1) -> " + salles.create(doublon));
    }

    private static void etape2Lecture(SalleService salles, MachineService machines) {
        titre(2, "Lecture : getById, getAll et chargement du parc");

        Salle premiere = salles.getAll().get(0);
        info("getById(" + premiere.getId() + ") -> " + premiere);

        info("getAll() -> " + salles.getAll().size() + " salle(s)");
        info("getAll() -> " + machines.getAll().size() + " machine(s)");

        Salle chargee = salles.avecSonParc(premiere.getId());
        info("parc de " + chargee.getCode() + " charge en une requete : "
                + chargee.getMachines().size() + " machine(s)");
        for (Machine machine : chargee.getMachines()) {
            info("   " + machine.getRef() + " (" + machine.getMarque() + ")");
        }
    }

    private static void etape3MiseAJour(SalleService salles) {
        titre(3, "Mise a jour : renommage d'une salle");

        Salle salle = salles.parCode("S3");
        info("avant  : " + salle);
        salle.setLibelle("Salle Multimedias et Audiovisuel");
        info("update -> " + salles.update(salle));
        info("apres  : " + salles.getById(salle.getId()));
    }

    private static void etape4Hql(MachineService machines, SalleService salles) {
        titre(4, "Requetes HQL : par marque, par prefixe, par salle");

        Tableau marques = new Tableau("MARQUE", "EFFECTIF");
        for (Object[] ligne : machines.repartitionParMarque()) {
            marques.ligne(ligne[0], ligne[1]);
        }
        System.out.println(marques.rendu());
        info("");

        List<Machine> dell = machines.parMarque("Dell");
        info("findByMarque(\"Dell\") -> " + dell.size() + " machine(s) : " + dell);

        List<Machine> prefixe = machines.parPrefixe("M-30");
        info("parPrefixe(\"M-30\") -> " + prefixe.size() + " machine(s)");

        Salle reseau = salles.parCode("S2");
        info("parc de " + reseau.getCode() + " -> " + machines.parcDe(reseau).size() + " machine(s)");

        info("recherche par libelle \"salle\" -> "
                + salles.rechercher("salle").size() + " salle(s)");
    }

    private static void etape5Inventaire(SalleService salles, MachineService machines) {
        titre(5, "Apport personnel - inventaire consolide du parc");

        InventaireParc inventaire = new InventaireParc();
        Tableau tableau = new Tableau("SALLE", "LIBELLE", "MACHINES", "MARQUES");
        for (InventaireParc.LigneInventaire ligne : inventaire.inventorier()) {
            tableau.ligne(
                    ligne.salle().getCode(),
                    ligne.salle().getLibelle(),
                    ligne.effectif(),
                    ligne.marques().isEmpty() ? "-" : String.join(", ", ligne.marques()));
        }
        System.out.println(tableau.rendu());

        InventaireParc.LigneInventaire meilleure = inventaire.salleLaPlusEquipee();
        info("salle la mieux equipee : " + (meilleure == null ? "aucune"
                : meilleure.salle().getCode() + " avec " + meilleure.effectif() + " machine(s)"));
        info("taux d'occupation : " + String.format("%.1f", inventaire.tauxOccupation()) + " %");
        info("effectifs par marque : " + inventaire.effectifsParMarque());
        info("salles sans machine : " + salles.inoccupees().size());
    }

    private static void etape6Purge(SalleService salles, MachineService machines) {
        titre(6, "Apport personnel - purge des salles vides");

        info("salles avant purge : " + salles.nombre());
        int supprimees = new InventaireParc().purgerSallesVides();
        info("salles supprimees : " + supprimees);
        info("salles apres purge : " + salles.nombre());
        info("machines preservees : " + machines.nombre());
        info("la salle " + JeuDeDonnees.SALLE_VIDE + " n'existe plus : "
                + (salles.parCode(JeuDeDonnees.SALLE_VIDE) == null));
    }

    private static void etape7Suppression(SalleService salles, MachineService machines) {
        titre(7, "Suppression en cascade : une salle emporte son parc");

        Salle cible = salles.parCode("S2");
        int parc = machines.parcDe(cible).size();
        info("salle " + cible.getCode() + " : " + parc + " machine(s) avant suppression");

        info("delete -> " + salles.delete(cible));
        info("machines restantes : " + machines.nombre());
        info("salle S2 encore presente : " + (salles.parCode("S2") != null));
    }

    private static void cloture() {
        System.out.println();
        System.out.println(LIGNE);
        info("transactions ouvertes : " + ExecuteurTransaction.ouvertes()
                + " | annulees : " + ExecuteurTransaction.annulees());
        info("Scenario termine : SessionFactory fermee, connexions liberees.");
        System.out.println(LIGNE);
    }
}
