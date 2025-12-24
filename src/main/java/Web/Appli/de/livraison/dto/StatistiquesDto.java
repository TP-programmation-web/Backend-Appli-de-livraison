package Web.Appli.de.livraison.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StatistiquesDto {
    private Integer assignees;
    private Integer completees;
    private Integer enAttente;
    private Integer enCours;
    private Double gains;
    private Double gainsHistorique;
    private Integer totalLivraisons;
    private Integer totalLivrees;
    private Integer totalEchecs;
    private Double successRate;
    private Integer livraisonsAujourdhui;
    private Double gainsDuJour;
}