package es.galworkspace.backend.security;

import org.springframework.web.filter.OncePerRequestFilter;
import es.galworkspace.backend.model.Usuario;
import es.galworkspace.backend.repository.UsuarioRepository;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import org.springframework.context.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.*;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.*;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.*;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.stereotype.Component;
import org.springframework.web.cors.*;
import java.io.IOException;
import java.util.*;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {
    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    UserDetailsService userDetailsService(UsuarioRepository r) {
        return username -> {
            try {
                return r.findById(Integer.valueOf(username))
                        .map(u -> User.withUsername(u.getId().toString()).password(u.getPasswordHash())
                                .authorities("ROLE_" + u.getRol().name().toUpperCase()).build())
                        .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado"));
            } catch (NumberFormatException e) {
                throw new UsernameNotFoundException("Identificador de usuario no válido");
            }
        };
    }

    @Bean
    SecurityFilterChain chain(HttpSecurity h, JwtFilter f) {
        try {
            return h.csrf(c -> c.disable()).cors(c -> c.configurationSource(x -> {
                var q = new CorsConfiguration();
                q.setAllowedOrigins(List.of("http://localhost:3000", "http://localhost:5173"));
                q.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
                q.setAllowedHeaders(List.of("Authorization", "Content-Type"));
                q.setAllowCredentials(true);
                return q;
            })).sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                    .authorizeHttpRequests(a -> a
                            .requestMatchers("/api/auth/login", "/error").permitAll().anyRequest().authenticated())
                    .addFilterBefore(f, UsernamePasswordAuthenticationFilter.class)
                    .exceptionHandling(e -> e
                            .authenticationEntryPoint((req, res, x) -> res.sendError(HttpStatus.UNAUTHORIZED.value())))
                    .build();
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }
}

@Component
class JwtFilter extends OncePerRequestFilter {
    private final JwtService jwt;
    private final UserDetailsService users;

    JwtFilter(JwtService j, UserDetailsService u) {
        jwt = j;
        users = u;
    }

    protected void doFilterInternal(HttpServletRequest r, HttpServletResponse s, FilterChain c)
            throws ServletException, IOException {
        String h = r.getHeader("Authorization");
        if (h != null && h.startsWith("Bearer "))
            jwt.validate(h.substring(7)).ifPresent(id -> {
                try {
                    var u = users.loadUserByUsername(id.toString());
                    SecurityContextHolder.getContext()
                            .setAuthentication(new UsernamePasswordAuthenticationToken(u, null, u.getAuthorities()));
                } catch (Exception ignored) {
                }
            });
        c.doFilter(r, s);
    }
}
