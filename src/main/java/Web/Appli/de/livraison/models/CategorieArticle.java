package Web.Appli.de.livraison.models;

import lombok.Getter;

@Getter
public enum CategorieArticle {
    HOMME("Homme"),
    FEMME("Femme"),
    ENFANT("Enfant"),
    MATERIEL("Matériel");

    private final String label;

    CategorieArticle(String label) {
        this.label = label;
    }

}