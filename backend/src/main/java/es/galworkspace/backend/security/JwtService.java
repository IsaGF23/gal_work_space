
package es.galworkspace.backend.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.Optional;
import java.util.Set;


/**
 * Servicio encargado de generar y validar los tokens JWT utilizados
 * para autenticar a los usuarios de la aplicación.
 */
@Service
@RequiredArgsConstructor
public class JwtService {

    private static final Set<String> ROLES_VALIDOS = Set.of("admin", "user");

    @Value("${app.jwt.secret}")
    private String secret;

    @Value("${app.jwt.expiration-minutes}")
    private long minutes;

    private SecretKey key;

    @PostConstruct
    void inicializar() {
        byte[] keyBytes = secret.getBytes(StandardCharsets.UTF_8);

        if (keyBytes.length < 32) {
            throw new IllegalArgumentException(
                    "app.jwt.secret debe tener al menos 32 bytes para HS256.");
        }

        if (minutes <= 0) {
            throw new IllegalArgumentException(
                    "app.jwt.expiration-minutes debe ser mayor que cero.");
        }

        key = Keys.hmacShaKeyFor(keyBytes);
    }

    public String create(Integer id, String role) {

        if (id == null || id <= 0) {
            throw new IllegalArgumentException(
                    "El identificador del usuario no es válido.");
        }

        if (!ROLES_VALIDOS.contains(role)) {
            throw new IllegalArgumentException(
                    "El rol del usuario no es válido.");
        }

        Instant ahora = Instant.now();

        return Jwts.builder()
                .subject(id.toString())
                .claim("role", role)
                .issuedAt(Date.from(ahora))
                .expiration(Date.from(ahora.plus(minutes, ChronoUnit.MINUTES)))
                .signWith(key, Jwts.SIG.HS256)
                .compact();
    }

    public Optional<Integer> validate(String token) {

        if (token == null || token.isBlank()) {
            return Optional.empty();
        }

        try {
            Claims claims = Jwts.parser()
                    .verifyWith(key)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();

            String subject = claims.getSubject();
            String role = claims.get("role", String.class);

            if (subject == null
                    || !subject.matches("[1-9]\\d*")
                    || !ROLES_VALIDOS.contains(role)
                    || claims.getExpiration() == null) {
                return Optional.empty();
            }

            return Optional.of(Integer.valueOf(subject));

        } catch (JwtException | IllegalArgumentException | ArithmeticException e) {
            return Optional.empty();
        }
    }
}
