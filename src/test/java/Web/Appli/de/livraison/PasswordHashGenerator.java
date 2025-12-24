package Web.Appli.de.livraison;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class PasswordHashGenerator {
    public static void main(String[] args) {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        String plainPassword = "mvondojean";
        String hashedPassword = encoder.encode(plainPassword);

        System.out.println("Mot de passe en clair: " + plainPassword);
        System.out.println("Mot de passe hashé: " + hashedPassword);
    }
}