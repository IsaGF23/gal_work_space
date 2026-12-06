
package es.galworkspace.backend.security;

import es.galworkspace.backend.repository.UsuarioRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.stereotype.Component;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.filter.OncePerRequestFilter;
import java.io.IOException;
import java.util.List;


/**
 * Configura la seguridad de la aplicación mediante Spring Security.
 * Gestiona la autenticación JWT y el control de acceso a los endpoints.
 */
@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    UserDetailsService userDetailsService(UsuarioRepository repository) {
        return username -> {
            try {
                return repository.findById(Integer.valueOf(username))
                    .map(usuario -> User
                        .withUsername(usuario.getId().toString())
                        .password(usuario.getPasswordHash())
                        .authorities("ROLE_" + usuario.getRol().name().toUpperCase())
                        .build())
                    .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado."));
            } catch (NumberFormatException e) {
                throw new UsernameNotFoundException("Identificador de usuario no válido.");
            }
        };
    }

    @Bean
    SecurityFilterChain chain(HttpSecurity http, JwtFilter jwtFilter, SecurityErrorHandler securityErrorHandler) {

        try {
            return http
                .csrf(csrf -> csrf.disable())
                .cors(cors -> cors.configurationSource(request -> {
                    CorsConfiguration configuration = new CorsConfiguration();

                    configuration.setAllowedOrigins(List.of(
                            "http://localhost:3000",
                            "http://localhost:5173"
                    ));

                    configuration.setAllowedMethods(List.of(
                            "GET", "POST", "PUT", "PATCH",
                            "DELETE", "OPTIONS"
                    ));

                    configuration.setAllowedHeaders(List.of(
                            "Authorization", "Content-Type"
                    ));

                    configuration.setAllowCredentials(true);

                    return configuration;
                }))
                .sessionManagement(session -> session
                    .sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                    .requestMatchers("/api/auth/login", "/images/**", "/error").permitAll()
                    .anyRequest().authenticated())
                .exceptionHandling(exceptions -> exceptions
                    .authenticationEntryPoint(securityErrorHandler)
                    .accessDeniedHandler(securityErrorHandler))
                .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class)
                .build();

        } catch (Exception e) {
            throw new IllegalStateException("Error al configurar la seguridad.", e);
        }
    }
}

@Component
@RequiredArgsConstructor
class JwtFilter extends OncePerRequestFilter {

    private final JwtService jwt;
    private final UserDetailsService users;

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain chain) throws ServletException, IOException {

        String authorization = request.getHeader("Authorization");

        if (authorization != null && authorization.startsWith("Bearer ")) {
            String token = authorization.substring(7);

            jwt.validate(token).ifPresent(id -> {
                try {
                    UserDetails user = users.loadUserByUsername(id.toString());

                    UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                        user,
                        null,
                        user.getAuthorities());

                    SecurityContextHolder.getContext()
                        .setAuthentication(authentication);

                } catch (UsernameNotFoundException ignored) {
                    SecurityContextHolder.clearContext();
                }
            });
        }

        chain.doFilter(request, response);
    }
}
