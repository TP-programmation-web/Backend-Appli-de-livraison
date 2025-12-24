package Web.Appli.de.livraison.dto;

import Web.Appli.de.livraison.models.CategorieArticle;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ArticleDto {
    private String id;
    private String nom;
    private CategorieArticle categorie;
    private Integer quantite;
    private Double prix;
    private String photo;
    private Double sousTotal;
}