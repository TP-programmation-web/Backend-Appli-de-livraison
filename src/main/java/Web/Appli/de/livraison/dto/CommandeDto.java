package Web.Appli.de.livraison.dto;

import Web.Appli.de.livraison.models.StatutCommande;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CommandeDto {
    private String id;
    private String clientNom;
    private String clientTelephone;
    private String adresse;
    private String codePostal;
    private String ville;
    private StatutCommande statut;
    private LocalDateTime dateCommande;
    private String heureLivraison;
    private Double total;
    private List<ArticleDto> articles;
    private String raisonEchec;
    private LocalDateTime dateDebutLivraison;
    private LocalDateTime dateFinLivraison;
    private Long dureeLivraisonMinutes;

    // Méthode pour calculer le total automatiquement
    public Double getTotal() {
        if (total != null && total > 0) {
            return total;
        }
        // Calculer depuis les articles
        if (articles != null && !articles.isEmpty()) {
            return articles.stream()
                    .mapToDouble(a -> a.getPrix() * a.getQuantite())
                    .sum();
        }
        return 0.0;
    }
}