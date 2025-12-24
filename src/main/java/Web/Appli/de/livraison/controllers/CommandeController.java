package Web.Appli.de.livraison.controllers;

import Web.Appli.de.livraison.dto.CommandeDto;
import Web.Appli.de.livraison.dto.StatistiquesDto;
import Web.Appli.de.livraison.models.StatutCommande;
import Web.Appli.de.livraison.services.CommandeService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/commandes")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "*", maxAge = 3600)
public class CommandeController {

    private final CommandeService commandeService;

    /**
     * Récupère les commandes assignées au livreur (EN_ATTENTE et EN_COURS)
     */
    @GetMapping("/assignees/{livreurId}")
    public ResponseEntity<List<CommandeDto>> getCommandesAssignees(@PathVariable String livreurId) {
        log.info("GET /api/commandes/assignees/{}", livreurId);
        List<CommandeDto> commandes = commandeService.getCommandesAssignees(livreurId);
        return ResponseEntity.ok(commandes);
    }

    /**
     * Récupère l'historique des commandes (LIVREE et ECHEC)
     */
    @GetMapping("/historique/{livreurId}")
    public ResponseEntity<List<CommandeDto>> getHistorique(@PathVariable String livreurId) {
        log.info("GET /api/commandes/historique/{}", livreurId);
        List<CommandeDto> historique = commandeService.getHistorique(livreurId);
        return ResponseEntity.ok(historique);
    }

    /**
     * Récupère une commande spécifique
     */
    @GetMapping("/{commandeId}/livreur/{livreurId}")
    public ResponseEntity<CommandeDto> getCommande(
            @PathVariable String commandeId,
            @PathVariable String livreurId) {
        log.info("GET /api/commandes/{}/livreur/{}", commandeId, livreurId);
        CommandeDto commande = commandeService.getCommandeById(commandeId, livreurId);
        return ResponseEntity.ok(commande);
    }

    /**
     * Démarre une livraison
     */
    @PostMapping("/{commandeId}/demarrer/{livreurId}")
    public ResponseEntity<CommandeDto> demarrerLivraison(
            @PathVariable String commandeId,
            @PathVariable String livreurId) {
        log.info("POST /api/commandes/{}/demarrer/{}", commandeId, livreurId);
        CommandeDto commande = commandeService.demarrerLivraison(commandeId, livreurId);
        return ResponseEntity.ok(commande);
    }

    /**
     * Termine une livraison avec succès (avec photo)
     */
    @PostMapping(value = "/{commandeId}/terminer-succes/{livreurId}",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<CommandeDto> terminerLivraisonSucces(
            @PathVariable String commandeId,
            @PathVariable String livreurId,
            @RequestPart("photo") MultipartFile photo) throws IOException {
        log.info("POST /api/commandes/{}/terminer-succes/{}", commandeId, livreurId);

        CommandeDto commande = commandeService.terminerLivraison(
                commandeId,
                livreurId,
                StatutCommande.LIVREE,
                photo,
                null
        );
        return ResponseEntity.ok(commande);
    }

    /**
     * Termine une livraison avec échec (avec raison)
     */
    @PostMapping("/{commandeId}/terminer-echec/{livreurId}")
    public ResponseEntity<CommandeDto> terminerLivraisonEchec(
            @PathVariable String commandeId,
            @PathVariable String livreurId,
            @RequestParam String raisonEchec) throws IOException {
        log.info("POST /api/commandes/{}/terminer-echec/{}", commandeId, livreurId);

        CommandeDto commande = commandeService.terminerLivraison(
                commandeId,
                livreurId,
                StatutCommande.ECHEC,
                null,
                raisonEchec
        );
        return ResponseEntity.ok(commande);
    }

    /**
     * Récupère les statistiques du livreur
     */
    @GetMapping("/statistiques/{livreurId}")
    public ResponseEntity<StatistiquesDto> getStatistiques(@PathVariable String livreurId) {
        log.info("GET /api/commandes/statistiques/{}", livreurId);
        StatistiquesDto statistiques = commandeService.getStatistiques(livreurId);
        return ResponseEntity.ok(statistiques);
    }
}