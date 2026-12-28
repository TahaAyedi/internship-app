package spring.internship.security;

import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.util.Date;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

@Component
public class JwtUtil {

    private final Key key;
    private final long validityInMilliseconds;

    // la clé vient de la configuration (32 caractères au minimum)
    public JwtUtil(@Value("${app.jwt.secret}") String secret,
            @Value("${app.jwt.validity-hours}") long validityHours) {
        this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.validityInMilliseconds = validityHours * 3_600_000;
    }

    // Générer un jeton JWT
    public String generateToken(String username) {
        Date now = new Date();
        return Jwts.builder()
                .setSubject(username)
                .setIssuedAt(now)
                .setExpiration(new Date(now.getTime() + validityInMilliseconds))
                .signWith(key)
                .compact();
    }

    // Nom d'utilisateur du jeton ; vide si le jeton est invalide ou expiré
    public Optional<String> extractUsername(String token) {
        try {
            return Optional.ofNullable(Jwts.parserBuilder().setSigningKey(key).build()
                    .parseClaimsJws(token).getBody().getSubject());
        } catch (JwtException | IllegalArgumentException e) {
            return Optional.empty();
        }
    }
}
