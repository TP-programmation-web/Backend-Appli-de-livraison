package Web.Appli.de.livraison.dto;

import Web.Appli.de.livraison.models.StatutCommande;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TerminerLivraisonRequest {

    @NotNull(message = "Le statut est obligatoire")
    private StatutCommande statut;

    private String raisonEchec; // Obligatoire si statut = ECHEC

    // La photo sera envoyée via MultipartFile dans le controller
}