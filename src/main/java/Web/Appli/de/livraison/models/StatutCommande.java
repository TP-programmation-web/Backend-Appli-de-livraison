package Web.Appli.de.livraison.models;

import lombok.Getter;

@Getter
public enum StatutCommande {
    EN_ATTENTE("En attente"),
    EN_COURS("En cours"),
    LIVREE("Livrée"),
    ECHEC("Échec");

    private final String label;

    StatutCommande(String label) {
        this.label = label;
    }

}