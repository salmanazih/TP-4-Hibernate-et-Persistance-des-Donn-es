package entities;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;
import java.util.Objects;

/**
 * Machine du parc : poste identifie par une reference constructeur.
 * <p>
 * Le lien vers la salle est materielise par une colonne de jointure. La
 * relation reste chargee avec la machine : une machine sans sa salle n'a pas de
 * sens metier, et la jointure est peu couteuse.
 */
@Entity
@Table(name = "machines")
public class Machine {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Column(nullable = false, unique = true, length = 32)
    private String ref;

    @Column(nullable = false, length = 40)
    private String marque;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "salle_id")
    private Salle salle;

    /** Constructeur requis par JPA. */
    public Machine() {
    }

    /**
     * @param ref    reference unique du poste
     * @param marque constructeur du poste
     */
    public Machine(String ref, String marque) {
        this.ref = ref;
        this.marque = marque;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getRef() {
        return ref;
    }

    public void setRef(String ref) {
        this.ref = ref;
    }

    public String getMarque() {
        return marque;
    }

    public void setMarque(String marque) {
        this.marque = marque;
    }

    public Salle getSalle() {
        return salle;
    }

    public void setSalle(Salle salle) {
        this.salle = salle;
    }

    @Override
    public boolean equals(Object autre) {
        if (this == autre) {
            return true;
        }
        if (!(autre instanceof Machine)) {
            return false;
        }
        Machine machine = (Machine) autre;
        return id != 0 && id == machine.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Machine#" + id + " [" + ref + "] " + marque;
    }
}
