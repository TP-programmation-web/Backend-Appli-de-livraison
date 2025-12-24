package Web.Appli.de.livraison.services;

import Web.Appli.de.livraison.dto.*;
import Web.Appli.de.livraison.models.Livreur;
import Web.Appli.de.livraison.exceptions.InvalidCredentialsException;
import Web.Appli.de.livraison.repositories.LivreurRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthService {

    private final LivreurRepository livreurRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public LoginResponse login(LoginRequest request) {
        log.info("Tentative de connexion pour l'email: {}", request.getEmail());

        Livreur livreur = livreurRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new InvalidCredentialsException("Identifiants invalides"));

        if (!passwordEncoder.matches(request.getPassword(), livreur.getPassword())) {
            log.warn("Mot de passe incorrect pour l'email: {}", request.getEmail());
            throw new InvalidCredentialsException("Identifiants invalides");
        }


        String token = jwtService.generateToken(livreur.getEmail(), livreur.getId());

        LivreurDto livreurDto = mapToDto(livreur);

        log.info("Connexion réussie pour le livreur: {} {}", livreur.getPrenom(), livreur.getNom());

        return LoginResponse.builder()
                .token(token)
                .type("Bearer")
                .livreur(livreurDto)
                .build();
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