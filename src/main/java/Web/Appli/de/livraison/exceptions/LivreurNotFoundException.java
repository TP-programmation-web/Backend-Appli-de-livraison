package Web.Appli.de.livraison.exceptions;

public class LivreurNotFoundException extends RuntimeException {
    public LivreurNotFoundException(String message) {
        super(message);
    }
}
