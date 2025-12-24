package Web.Appli.de.livraison.services;

import Web.Appli.de.livraison.dto.*;
import Web.Appli.de.livraison.models.*;
import Web.Appli.de.livraison.exceptions.*;
import Web.Appli.de.livraison.services.*;
import Web.Appli.de.livraison.repositories.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;


import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class CommandeService {

    private final CommandeRepository commandeRepository;
    private final LivreurRepository livreurRepository;
    private final NotificationService notificationService;

    /**
     * Récupère les commandes assignées (EN_ATTENTE et EN_COURS)
     */
    public List<CommandeDto> getCommandesAssignees(String livreurId) {
        log.info("Récupération des commandes assignées pour le livreur: {}", livreurId);

        List<StatutCommande> statuts = Arrays.asList(StatutCommande.EN_ATTENTE, StatutCommande.EN_COURS);
        List<Commande> commandes = commandeRepository.findByLivreurIdAndStatutIn(livreurId, statuts);

        return commandes.stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    /**
     * Récupère l'historique (LIVREE et ECHEC)
     */
    public List<CommandeDto> getHistorique(String livreurId) {
        log.info("Récupération de l'historique pour le livreur: {}", livreurId);

        List<StatutCommande> statuts = Arrays.asList(StatutCommande.LIVREE, StatutCommande.ECHEC);
        List<Commande> commandes = commandeRepository.findByLivreurIdAndStatutInOrderByDateFinLivraisonDesc(
                livreurId, statuts
        );

        return commandes.stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    /**
     * Démarre une livraison
     */
    @Transactional
    public CommandeDto demarrerLivraison(String commandeId, String livreurId) {
        log.info("Démarrage de la livraison {} par le livreur {}", commandeId, livreurId);

        Commande commande = commandeRepository.findById(commandeId)
                .orElseThrow(() -> new CommandeNotFoundException("Commande non trouvée: " + commandeId));

        // Vérifications
        if (!commande.getLivreur().getId().equals(livreurId)) {
            throw new InvalidOperationException("Cette commande n'est pas assignée à ce livreur");
        }

        if (commande.getStatut() != StatutCommande.EN_ATTENTE) {
            throw new InvalidOperationException("Cette commande n'est pas en attente");
        }

        commande.demarrerLivraison();
        Commande savedCommande = commandeRepository.save(commande);

        log.info("Livraison {} démarrée avec succès", commandeId);
        return mapToDto(savedCommande);
    }

    /**
     * Termine une livraison (succès ou échec)
     */
    @Transactional
    public CommandeDto terminerLivraison(
            String commandeId,
            String livreurId,
            StatutCommande nouveauStatut,
            MultipartFile photo,
            String raisonEchec
    ) throws IOException {
        log.info("Terminaison de la livraison {} avec statut {}", commandeId, nouveauStatut);

        Commande commande = commandeRepository.findById(commandeId)
                .orElseThrow(() -> new CommandeNotFoundException("Commande non trouvée: " + commandeId));

        // Vérifications
        if (!commande.getLivreur().getId().equals(livreurId)) {
            throw new InvalidOperationException("Cette commande n'est pas assignée à ce livreur");
        }

        if (commande.getStatut() != StatutCommande.EN_COURS) {
            throw new InvalidOperationException("Cette commande n'est pas en cours");
        }

        if (nouveauStatut != StatutCommande.LIVREE && nouveauStatut != StatutCommande.ECHEC) {
            throw new InvalidOperationException("Statut invalide pour terminer une livraison");
        }

        // Validation des données requises
        if (nouveauStatut == StatutCommande.LIVREE && (photo == null || photo.isEmpty())) {
            throw new InvalidOperationException("La photo de confirmation est obligatoire pour une livraison réussie");
        }

        if (nouveauStatut == StatutCommande.ECHEC && (raisonEchec == null || raisonEchec.trim().isEmpty())) {
            throw new InvalidOperationException("La raison de l'échec est obligatoire");
        }

        // Traiter la photo
        byte[] photoBytes = null;
        if (photo != null && !photo.isEmpty()) {
            photoBytes = photo.getBytes();
        }

        // Terminer la livraison
        commande.terminerLivraison(nouveauStatut, photoBytes, raisonEchec);

        // Mettre à jour les statistiques du livreur
        Livreur livreur = commande.getLivreur();
        if (nouveauStatut == StatutCommande.LIVREE) {
            livreur.incrementerLivraisons();
            livreurRepository.save(livreur);
        }

        Commande savedCommande = commandeRepository.save(commande);

        // Envoyer notification à l'admin
        if (nouveauStatut == StatutCommande.ECHEC) {
            notificationService.notifierEchecLivraison(commande, raisonEchec);
        } else {
            notificationService.notifierSuccesLivraison(commande);
        }

        log.info("Livraison {} terminée avec statut {}", commandeId, nouveauStatut);
        return mapToDto(savedCommande);
    }

    /**
     * Récupère les statistiques d'un livreur
     */
    public StatistiquesDto getStatistiques(String livreurId) {
        log.info("Calcul des statistiques pour le livreur: {}", livreurId);

        Livreur livreur = livreurRepository.findById(livreurId)
                .orElseThrow(() -> new LivreurNotFoundException("Livreur non trouvé: " + livreurId));

        // Commandes actives
        List<StatutCommande> statutsActifs = Arrays.asList(StatutCommande.EN_ATTENTE, StatutCommande.EN_COURS);
        List<Commande> commandesActives = commandeRepository.findByLivreurIdAndStatutIn(livreurId, statutsActifs);

        // Historique
        List<StatutCommande> statutsHistorique = Arrays.asList(StatutCommande.LIVREE, StatutCommande.ECHEC);
        List<Commande> historique = commandeRepository.findByLivreurIdAndStatutInOrderByDateFinLivraisonDesc(
                livreurId, statutsHistorique
        );

        // Calculs
        int assignees = commandesActives.size();
        int enAttente = (int) commandesActives.stream()
                .filter(c -> c.getStatut() == StatutCommande.EN_ATTENTE)
                .count();
        int enCours = (int) commandesActives.stream()
                .filter(c -> c.getStatut() == StatutCommande.EN_COURS)
                .count();

        double gains = commandesActives.stream()
                .mapToDouble(c -> c.getTotal() * 0.15)
                .sum();

        int totalLivrees = (int) historique.stream()
                .filter(c -> c.getStatut() == StatutCommande.LIVREE)
                .count();

        int totalEchecs = (int) historique.stream()
                .filter(c -> c.getStatut() == StatutCommande.ECHEC)
                .count();

        double gainsHistorique = historique.stream()
                .filter(c -> c.getStatut() == StatutCommande.LIVREE)
                .mapToDouble(c -> c.getTotal() * 0.15)
                .sum();

        double successRate = historique.isEmpty() ? 100.0 :
                (totalLivrees * 100.0 / historique.size());

        // Statistiques du jour
        LocalDateTime debutJour = LocalDateTime.of(LocalDate.now(), LocalTime.MIN);
        Long livraisonsAujourdhui = commandeRepository.countByLivreurIdAndStatutInAndDateAfter(
                livreurId, Arrays.asList(StatutCommande.LIVREE), debutJour
        );

        Double totalJour = commandeRepository.sumTotalByLivreurIdAndStatut(livreurId, StatutCommande.LIVREE);
        double gainsDuJour = (totalJour != null ? totalJour : 0.0) * 0.15;

        return StatistiquesDto.builder()
                .assignees(assignees)
                .completees(totalLivrees)
                .enAttente(enAttente)
                .enCours(enCours)
                .gains(gains)
                .gainsHistorique(gainsHistorique)
                .totalLivraisons(historique.size())
                .totalLivrees(totalLivrees)
                .totalEchecs(totalEchecs)
                .successRate(successRate)
                .livraisonsAujourdhui(livraisonsAujourdhui.intValue())
                .gainsDuJour(gainsDuJour)
                .build();
    }

    /**
     * Récupère une commande par son ID
     */
    public CommandeDto getCommandeById(String commandeId, String livreurId) {
        Commande commande = commandeRepository.findById(commandeId)
                .orElseThrow(() -> new CommandeNotFoundException("Commande non trouvée: " + commandeId));

        if (!commande.getLivreur().getId().equals(livreurId)) {
            throw new InvalidOperationException("Accès non autorisé à cette commande");
        }

        return mapToDto(commande);
    }

    /**
     * Convertit une entité Commande en DTO
     */
    private CommandeDto mapToDto(Commande commande) {
        List<ArticleDto> articlesDto = commande.getArticles().stream()
                .map(this::mapArticleToDto)
                .collect(Collectors.toList());

        return CommandeDto.builder()
                .id(commande.getId())
                .clientNom(commande.getClientNom())
                .clientTelephone(commande.getClientTelephone())
                .adresse(commande.getAdresse())
                .codePostal(commande.getCodePostal())
                .ville(commande.getVille())
                .statut(commande.getStatut())
                .dateCommande(commande.getDateCommande())
                .heureLivraison(commande.getHeureLivraison())
                .total(commande.getTotal())
                .articles(articlesDto)
                .raisonEchec(commande.getRaisonEchec())
                .dateDebutLivraison(commande.getDateDebutLivraison())
                .dateFinLivraison(commande.getDateFinLivraison())
                .dureeLivraisonMinutes(commande.getDureeLivraisonMinutes())
                .build();
    }

    private ArticleDto mapArticleToDto(Article article) {
        return ArticleDto.builder()
                .id(article.getId())
                .nom(article.getNom())
                .categorie(article.getCategorie())
                .quantite(article.getQuantite())
                .prix(article.getPrix())
                .photo(article.getPhoto())
                .sousTotal(article.getSousTotal())
                .build();
    }
}