package Web.Appli.de.livraison.services;

import Web.Appli.de.livraison.dto.*;
import Web.Appli.de.livraison.models.Livreur;
import Web.Appli.de.livraison.exceptions.LivreurNotFoundException;
import Web.Appli.de.livraison.repositories.LivreurRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class LivreurService {

    private final LivreurRepository livreurRepository;

    /**
     * Récupère les informations d'un livreur
     */
    public LivreurDto getLivreurById(String livreurId) {
        log.info("Récupération des informations du livreur: {}", livreurId);

        Livreur livreur = livreurRepository.findById(livreurId)
                .orElseThrow(() -> new LivreurNotFoundException("Livreur non trouvé: " + livreurId));

        return mapToDto(livreur);
    }

    /**
     * Met à jour les informations d'un livreur
     */
    @Transactional
    public LivreurDto updateLivreur(String livreurId, UpdateLivreurRequest request) {
        log.info("Mise à jour des informations du livreur: {}", livreurId);

        Livreur livreur = livreurRepository.findById(livreurId)
                .orElseThrow(() -> new LivreurNotFoundException("Livreur non trouvé: " + livreurId));

        // Mise à jour des champs si fournis
        if (request.getNom() != null && !request.getNom().trim().isEmpty()) {
            livreur.setNom(request.getNom().trim());
        }

        if (request.getPrenom() != null && !request.getPrenom().trim().isEmpty()) {
            livreur.setPrenom(request.getPrenom().trim());
        }

        if (request.getEmail() != null && !request.getEmail().trim().isEmpty()) {
            // Vérifier que l'email n'est pas déjà utilisé par un autre livreur
            if (!request.getEmail().equals(livreur.getEmail()) &&
                    livreurRepository.existsByEmail(request.getEmail())) {
                throw new IllegalArgumentException("Cet email est déjà utilisé");
            }
            livreur.setEmail(request.getEmail().trim());
        }

        if (request.getTelephone() != null && !request.getTelephone().trim().isEmpty()) {
            livreur.setTelephone(request.getTelephone().trim());
        }

        if (request.getVehicule() != null && !request.getVehicule().trim().isEmpty()) {
            livreur.setVehicule(request.getVehicule().trim());
        }


        Livreur savedLivreur = livreurRepository.save(livreur);

        log.info("Informations du livreur {} mises à jour avec succès", livreurId);
        return mapToDto(savedLivreur);
    }

    /**
     * Met à jour le token Firebase pour les notifications push
     */
    @Transactional
    public void updateFirebaseToken(String livreurId, String token) {
        log.info("Mise à jour du token Firebase pour le livreur: {}", livreurId);

        Livreur livreur = livreurRepository.findById(livreurId)
                .orElseThrow(() -> new LivreurNotFoundException("Livreur non trouvé: " + livreurId));

        livreurRepository.save(livreur);
    }

    private LivreurDto mapToDto(Livreur livreur) {
        return LivreurDto.builder()
                .id(livreur.getId())
                .nom(livreur.getNom())
                .prenom(livreur.getPrenom())
                .email(livreur.getEmail())
                .telephone(livreur.getTelephone())
                .vehicule(livreur.getVehicule())
                .note(livreur.getNote())
                .totalLivraisons(livreur.getTotalLivraisons())
                .build();
    }
}