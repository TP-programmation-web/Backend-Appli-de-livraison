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
    private final PasswordEncoder passwordEncoder;  // ← Doit être injecté
    private final JwtService jwtService;

    public LoginResponse login(LoginRequest request) {
        Livreur livreur = livreurRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new InvalidCredentialsException("Identifiants invalides"));

        if (!passwordEncoder.matches(request.getPassword(), livreur.getPassword())) {
            log.error("Mot de passe incorrect. Reçu: {}, DB: {}",
                    request.getPassword(), livreur.getPassword());
            throw new InvalidCredentialsException("Identifiants invalides");
        }

        String token = jwtService.generateToken(livreur.getEmail(), livreur.getId());

        return LoginResponse.builder()
                .token(token)
                .livreur(mapToDto(livreur))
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