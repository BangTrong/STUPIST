package com.studypulse.backend;

import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.security.oauth2.core.*;
import org.springframework.security.oauth2.jose.jws.SignatureAlgorithm;
import java.time.Instant;

@Service
public class FirebaseIdentity {
    private final PlayerRepository players;
    private final JwtDecoder decoder;
    public FirebaseIdentity(PlayerRepository players, @org.springframework.beans.factory.annotation.Value("${firebase.project-id}") String projectId) {
        this.players = players;
        String issuer = "https://securetoken.google.com/" + projectId;
        NimbusJwtDecoder d = NimbusJwtDecoder.withJwkSetUri("https://www.googleapis.com/service_accounts/v1/jwk/securetoken@system.gserviceaccount.com").jwsAlgorithm(SignatureAlgorithm.RS256).build();
        OAuth2TokenValidator<Jwt> claims = jwt -> {
            Instant now = Instant.now();
            Object rawAuthTime = jwt.getClaims().get("auth_time");
            Instant authTime = rawAuthTime instanceof Number n ? Instant.ofEpochSecond(n.longValue()) : null;
            String uid = jwt.getSubject();
            boolean valid = jwt.getAudience() != null && jwt.getAudience().size() == 1 && jwt.getAudience().contains(projectId)
                && uid != null && !uid.isBlank() && uid.length() <= 128
                && jwt.getExpiresAt() != null && jwt.getExpiresAt().isAfter(now)
                && jwt.getIssuedAt() != null && !jwt.getIssuedAt().isAfter(now)
                && authTime != null && !authTime.isAfter(now)
                && jwt.getHeaders().get("kid") instanceof String kid && !kid.isBlank();
            return valid ? OAuth2TokenValidatorResult.success() : OAuth2TokenValidatorResult.failure(new OAuth2Error("invalid_token"));
        };
        d.setJwtValidator(new DelegatingOAuth2TokenValidator<>(JwtValidators.createDefaultWithIssuer(issuer), claims));
        this.decoder = d;
    }
    public synchronized Player current() {
        var attrs = (ServletRequestAttributes) RequestContextHolder.currentRequestAttributes();
        String header = attrs.getRequest().getHeader("Authorization");
        if (header == null || !header.startsWith("Bearer ")) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        Jwt token;
        try { token = decoder.decode(header.substring(7)); }
        catch (RuntimeException e) { throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid Firebase token"); }
        String name = token.getClaimAsString("name");
        if (name == null || name.isBlank()) name = "Player";
        final String display = name.substring(0, Math.min(100, name.length()));
        return players.findByFirebaseUid(token.getSubject()).orElseGet(() -> players.save(new Player(token.getSubject(), display)));
    }
    public void require(Long id) {
        if (!current().getId().equals(id)) throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Wrong player");
    }
}
