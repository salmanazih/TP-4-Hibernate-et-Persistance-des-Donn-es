package dao;

import java.util.List;

/**
 * Contrat de persistance generique.
 * <p>
 * Toutes les entites du domaine passent par ce meme contrat : la couche metier
 * ne connait donc aucune API Hibernate, et remplacer la technologie de stockage
 * ne demanderait de toucher qu'aux implementations.
 *
 * @param <T> type d'entite manipulee
 */
public interface IDao<T> {

    /**
     * Enregistre une nouvelle entite. L'identifiant genere est reporte sur
     * l'objet transmis par Hibernate.
     *
     * @param entite entite a inserer
     * @return vrai si l'insertion a abouti
     */
    boolean create(T entite);

    /**
     * Supprime une entite existante.
     *
     * @param entite entite a retirer
     * @return vrai si la suppression a abouti
     */
    boolean delete(T entite);

    /**
     * Met a jour une entite existante.
     *
     * @param entite entite porteuse des nouvelles valeurs
     * @return vrai si la mise a jour a abouti
     */
    boolean update(T entite);

    /**
     * Recherche une entite par sa cle primaire.
     *
     * @param id identifiant recherche
     * @return l'entite trouvee, ou null
     */
    T getById(int id);

    /**
     * Liste toutes les entites du type.
     *
     * @return la liste complete, jamais null
     */
    List<T> getAll();
}
