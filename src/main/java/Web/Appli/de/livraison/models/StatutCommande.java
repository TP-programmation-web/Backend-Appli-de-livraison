package Web.Appli.de.livraison.models;

public enum StatutCommande {
    EN_ATTENTE("En attente"),
    EN_COURS("En cours"),
    LIVREE("Livrée"),
    ECHEC("Échec");

    private final String label;

    StatutCommande(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}