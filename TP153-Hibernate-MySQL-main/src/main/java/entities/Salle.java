package entities;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.OneToMany;
import javax.persistence.Table;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Salle informatique : conteneur logique d'un parc de machines.
 * <p>
 * Le code identifie la salle de facon unique, le libelle porte son usage. La
 * collection de machines est chargee paresseusement et cascade sur les
 * operations d'ecriture : supprimer une salle supprime son parc.
 */
@Entity
@Table(name = "salles")
public class Salle {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Column(nullable = false, unique = true, length = 16)
    private String code;

    @Column(nullable = false, length = 80)
    private String libelle;

    @OneToMany(mappedBy = "salle", cascade = CascadeType.ALL,
            fetch = FetchType.LAZY, orphanRemoval = true)
    private List<Machine> machines = new ArrayList<>();

    /** Constructeur requis par JPA. */
    public Salle() {
    }

    /**
     * @param code    identifiant court de la salle
     * @param libelle intitule lisible
     */
    public Salle(String code, String libelle) {
        this.code = code;
        this.libelle = libelle;
    }

    /**
     * Rattache une machine a la salle en maintenant les deux cotes de
     * l'association.
     *
     * @param machine machine a rattacher
     */
    public void ajouterMachine(Machine machine) {
        machines.add(machine);
        machine.setSalle(this);
    }

    /**
     * Detache une machine de la salle.
     *
     * @param machine machine a detacher
     */
    public void retirerMachine(Machine machine) {
        machines.remove(machine);
        machine.setSalle(null);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getLibelle() {
        return libelle;
    }

    public void setLibelle(String libelle) {
        this.libelle = libelle;
    }

    public List<Machine> getMachines() {
        return machines;
    }

    public void setMachines(List<Machine> machines) {
        this.machines = machines;
    }

    @Override
    public boolean equals(Object autre) {
        if (this == autre) {
            return true;
        }
        if (!(autre instanceof Salle)) {
            return false;
        }
        Salle salle = (Salle) autre;
        return id != 0 && id == salle.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Salle#" + id + " [" + code + "] " + libelle;
    }
}
