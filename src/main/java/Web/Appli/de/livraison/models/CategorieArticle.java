package Web.Appli.de.livraison.models;

public enum CategorieArticle {
    HOMME("Homme"),
    FEMME("Femme"),
    ENFANT("Enfant"),
    MATERIEL("Matériel");

    private final String label;

    CategorieArticle(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}