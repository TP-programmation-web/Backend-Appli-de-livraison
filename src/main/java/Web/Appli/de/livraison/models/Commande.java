package Web.Appli.de.livraison.models;

import Web.Appli.de.livraison.models.StatutCommande;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "commande")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Commande {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @Column(name = "nom_client", nullable = false)
    private String clientNom;

    @Column(name = "telephone_client", nullable = false)
    private String clientTelephone;

    @Column(nullable = false)
    private String adresse;

    @Column(name = "code_postal")
    private String codePostal;

    @Column(nullable = false)
    private String ville;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatutCommande statut = StatutCommande.EN_ATTENTE;

    @Column(name = "date_commande", nullable = false)
    private LocalDateTime dateCommande;

    @Column(name = "heure_livraison")
    private String heureLivraison;

    @Column(nullable = false)
    private Double total;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "livreur_id")
    private Livreur livreur;

    @OneToMany(mappedBy = "commande", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @JsonManagedReference
    @Builder.Default
    private List<Article> articles = new ArrayList<>();

    @Column(name = "raison_echec", columnDefinition = "TEXT")
    private String raisonEchec; // Pour les échecs de livraison

    @Lob
    @Column(name = "photo_confirmation", columnDefinition = "LONGBLOB")
    private byte[] photoConfirmation; // Photo de confirmation de livraison

    @Column(name = "date_debut_livraison")
    private LocalDateTime dateDebutLivraison;

    @Column(name = "date_fin_livraison")
    private LocalDateTime dateFinLivraison;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    // Méthodes utilitaires
    public void addArticle(Article article) {
        articles.add(article);
        article.setCommande(this);
    }

    public void removeArticle(Article article) {
        articles.remove(article);
        article.setCommande(null);
    }

    public void demarrerLivraison() {
        this.statut = StatutCommande.EN_COURS;
        this.dateDebutLivraison = LocalDateTime.now();
    }

    public void terminerLivraison(StatutCommande nouveauStatut, byte[] photo, String raison) {
        if (nouveauStatut == StatutCommande.LIVREE || nouveauStatut == StatutCommande.ECHEC) {
            this.statut = nouveauStatut;
            this.dateFinLivraison = LocalDateTime.now();

            if (nouveauStatut == StatutCommande.LIVREE) {
                this.photoConfirmation = photo;
            } else {
                this.raisonEchec = raison;
            }
        }
    }

    // Calculer la durée de livraison en minutes
    public Long getDureeLivraisonMinutes() {
        if (dateDebutLivraison != null && dateFinLivraison != null) {
            return java.time.Duration.between(dateDebutLivraison, dateFinLivraison).toMinutes();
        }
        return null;
    }
}