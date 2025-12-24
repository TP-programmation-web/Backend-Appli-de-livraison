package Web.Appli.de.livraison.models;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "livreur")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Livreur {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column (name="id")
    private String id;

    @Column(nullable = false)
    private String nom;

    @Column(nullable = true)
    private String prenom;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    private String password;

    @Column(nullable = false)
    private String telephone;

    private String vehicule;

    @Column(columnDefinition = "DECIMAL(3,2) DEFAULT 5.0")
    private Double note = 5.0;

    @Column(name = "total_livraisons", columnDefinition = "INTEGER DEFAULT 0")
    private Integer totalLivraisons = 0;


    // Méthode pour incrémenter le nombre de livraisons
    public void incrementerLivraisons() {
        this.totalLivraisons++;
    }

    // Méthode pour mettre à jour la note
    public void updateNote(Double nouvelleNote) {
        if (this.note == null) {
            this.note = nouvelleNote;
        } else {
            // Moyenne pondérée
            this.note = (this.note * this.totalLivraisons + nouvelleNote) / (this.totalLivraisons + 1);
        }
    }
}