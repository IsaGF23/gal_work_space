package es.galworkspace.backend.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.time.*;
import java.util.*;

@Service
public class JwtService {
    private final String secret;
    private final long minutes;

    public JwtService(@Value("${app.jwt.secret}") String s, @Value("${app.jwt.expiration-minutes}") long m) {
        secret = s;
        minutes = m;
    }

    private String b(String s) {
        return Base64.getUrlEncoder().withoutPadding().encodeToString(s.getBytes(StandardCharsets.UTF_8));
    }

    private String sign(String s) {
        try {
            Mac m = Mac.getInstance("HmacSHA256");
            m.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            return Base64.getUrlEncoder().withoutPadding()
                    .encodeToString(m.doFinal(s.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }

    public String create(Integer id, String role) {
        long exp = Instant.now().plus(minutes, java.time.temporal.ChronoUnit.MINUTES).getEpochSecond();
        String h = b("{\"alg\":\"HS256\",\"typ\":\"JWT\"}"),
                p = b("{\"sub\":\"" + id + "\",\"role\":\"" + role + "\",\"exp\":" + exp + "}");
        return h + "." + p + "." + sign(h + "." + p);
    }

    public Optional<Integer> validate(String token) {
        try {
            String[] a = token.split("\\.");
            if (a.length != 3 || !sign(a[0] + "." + a[1]).equals(a[2]))
                return Optional.empty();
            String p = new String(Base64.getUrlDecoder().decode(a[1]), StandardCharsets.UTF_8);
            long exp = Long.parseLong(p.replaceAll(".*\\\"exp\\\":(\\d+).*", "$1"));
            if (exp < Instant.now().getEpochSecond())
                return Optional.empty();
            return Optional.of(Integer.valueOf(p.replaceAll(".*\\\"sub\\\":\\\"(\\d+)\\\".*", "$1")));
        } catch (Exception e) {
            return Optional.empty();
        }
    }
}
