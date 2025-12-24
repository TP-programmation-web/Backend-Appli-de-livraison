package Web.Appli.de.livraison.services;

import Web.Appli.de.livraison.models.Commande;
// import com.google.firebase.messaging.FirebaseMessaging;
// import com.google.firebase.messaging.Message;
// import com.google.firebase.messaging.Notification;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationService {

    /**
     * Notifie l'admin en cas d'échec de livraison
     */
    public void notifierEchecLivraison(Commande commande, String raison) {
        log.warn("Échec de livraison pour la commande {}: {}", commande.getId(), raison);

        // TODO: Implémenter l'envoi de notification à l'admin
        // Vous pouvez stocker le token Firebase de l'admin dans la configuration
        // ou dans une table dédiée

        String titre = "Échec de livraison - " + commande.getId();
        String corps = String.format(
                "Commande: %s\nClient: %s\nAdresse: %s, %s\nRaison: %s",
                commande.getId(),
                commande.getClientNom(),
                commande.getAdresse(),
                commande.getVille(),
                raison
        );

        log.info("Notification d'échec à envoyer: {}", corps);
        // envoyerNotification(adminToken, titre, corps);
    }

    /**
     * Notifie l'admin du succès de la livraison
     */
    public void notifierSuccesLivraison(Commande commande) {
        log.info("Livraison réussie pour la commande {}", commande.getId());

        String titre = "Livraison réussie - " + commande.getId();
        String corps = String.format(
                "La commande %s a été livrée avec succès à %s (%s)",
                commande.getId(),
                commande.getClientNom(),
                commande.getVille()
        );

        log.info("Notification de succès à envoyer: {}", corps);
        // envoyerNotification(adminToken, titre, corps);
    }

    /**
     * Notifie un livreur d'une nouvelle commande assignée
     */
    public void notifierNouvelleCommande(String firebaseToken, Commande commande) {
        if (firebaseToken == null || firebaseToken.trim().isEmpty()) {
            log.warn("Token Firebase non disponible pour le livreur de la commande {}", commande.getId());
            return;
        }

        String titre = "Nouvelle commande assignée";
        String corps = String.format(
                "Commande %s - Client: %s\nAdresse: %s, %s",
                commande.getId(),
                commande.getClientNom(),
                commande.getAdresse(),
                commande.getVille()
        );

        log.info("Notification à envoyer au livreur: {}", corps);
        // envoyerNotification(firebaseToken, titre, corps);
    }

    /**
     * Envoie une notification push via Firebase Cloud Messaging
     * DÉSACTIVÉ - À activer quand Firebase sera configuré
     */
    /*
    private void envoyerNotification(String token, String titre, String corps) {
        try {
            Notification notification = Notification.builder()
                    .setTitle(titre)
                    .setBody(corps)
                    .build();

            Message message = Message.builder()
                    .setToken(token)
                    .setNotification(notification)
                    .build();

            String response = FirebaseMessaging.getInstance().send(message);
            log.info("Notification envoyée avec succès. Response: {}", response);

        } catch (Exception e) {
            log.error("Erreur lors de l'envoi de la notification: {}", e.getMessage());
        }
    }
    */
}