package Web.Appli.de.livraison.controllers;

import Web.Appli.de.livraison.dto.LivreurDto;
import Web.Appli.de.livraison.dto.LoginRequest;
import Web.Appli.de.livraison.dto.LoginResponse;
import Web.Appli.de.livraison.dto.UpdateLivreurRequest;
import Web.Appli.de.livraison.services.AuthService;
import Web.Appli.de.livraison.services.LivreurService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "*", maxAge = 3600)
public class LivreurController {

    private final LivreurService livreurService;
    private final AuthService authService;

    /**
     * Login
     */
    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        log.info("POST /api/auth/login - email: {}", request.getEmail());
        LoginResponse response = authService.login(request);
        return ResponseEntity.ok(response);
    }

    /**
     * Health check
     */
    @GetMapping("/auth/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("Service d'authentification opérationnel");
    }

    /**
     * Récupère les informations d'un livreur
     */
    @GetMapping("/livreurs/{livreurId}")
    public ResponseEntity<LivreurDto> getLivreur(@PathVariable String livreurId) {
        log.info("GET /api/livreurs/{}", livreurId);
        LivreurDto livreur = livreurService.getLivreurById(livreurId);
        return ResponseEntity.ok(livreur);
    }

    /**
     * Met à jour les informations d'un livreur
     */
    @PutMapping("/livreurs/{livreurId}")
    public ResponseEntity<LivreurDto> updateLivreur(
            @PathVariable String livreurId,
            @Valid @RequestBody UpdateLivreurRequest request) {
        log.info("PUT /api/livreurs/{}", livreurId);
        LivreurDto livreur = livreurService.updateLivreur(livreurId, request);
        return ResponseEntity.ok(livreur);
    }

    /**
     * Met à jour le token Firebase
     */
    @PostMapping("/livreurs/{livreurId}/firebase-token")
    public ResponseEntity<Void> updateFirebaseToken(
            @PathVariable String livreurId,
            @RequestParam String token) {
        log.info("POST /api/livreurs/{}/firebase-token", livreurId);
        livreurService.updateFirebaseToken(livreurId, token);
        return ResponseEntity.ok().build();
    }
}