package Web.Appli.de.livraison.repositories;

import Web.Appli.de.livraison.models.Commande;
import Web.Appli.de.livraison.models.StatutCommande;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface CommandeRepository extends JpaRepository<Commande, String> {

    // Commandes assignées à un livreur (en attente ou en cours)
    List<Commande> findByLivreurIdAndStatutIn(String livreurId, List<StatutCommande> statuts);

    // Historique d'un livreur (livrées ou échecs)
    List<Commande> findByLivreurIdAndStatutInOrderByDateFinLivraisonDesc(
            String livreurId,
            List<StatutCommande> statuts
    );

    // Toutes les commandes d'un livreur
    List<Commande> findByLivreurIdOrderByCreatedAtDesc(String livreurId);

    // Compter les commandes par statut pour un livreur
    Long countByLivreurIdAndStatut(String livreurId, StatutCommande statut);

    // Commandes en attente non assignées
    List<Commande> findByStatutAndLivreurIsNull(StatutCommande statut);

    // Statistiques pour un livreur
    @Query("SELECT SUM(c.total) FROM Commande c WHERE c.livreur.id = :livreurId AND c.statut = :statut")
    Double sumTotalByLivreurIdAndStatut(@Param("livreurId") String livreurId, @Param("statut") StatutCommande statut);

    @Query("SELECT COUNT(c) FROM Commande c WHERE c.livreur.id = :livreurId AND c.statut IN :statuts AND c.dateCommande >= :dateDebut")
    Long countByLivreurIdAndStatutInAndDateAfter(
            @Param("livreurId") String livreurId,
            @Param("statuts") List<StatutCommande> statuts,
            @Param("dateDebut") LocalDateTime dateDebut
    );
}