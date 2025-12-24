package Web.Appli.de.livraison.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UpdateLivreurRequest {

    private String nom;

    private String prenom;

    @Email(message = "Format d'email invalide")
    private String email;

    @Pattern(regexp = "^\\+237 [0-9] [0-9]{2} [0-9]{2} [0-9]{2} [0-9]{2}$",
            message = "Format de téléphone invalide (ex: +237 6 77 88 99 00)")
    private String telephone;

    private String vehicule;

    private String firebaseToken;
}