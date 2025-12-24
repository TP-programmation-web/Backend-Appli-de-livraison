package Web.Appli.de.livraison.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LivreurDto {
    private String id;
    private String nom;
    private String prenom;
    private String email;
    private String telephone;
    private String vehicule;
    private Double note;
    private Integer totalLivraisons;
}