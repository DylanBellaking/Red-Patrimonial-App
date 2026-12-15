package cl.duoc.redpatrimonial.config;

import cl.duoc.redpatrimonial.security.JwtAuthFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

import static org.springframework.security.web.util.matcher.AntPathRequestMatcher.antMatcher;

@Configuration
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthFilter jwtAuthFilter;

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .csrf(AbstractHttpConfigurer::disable)
            .cors(c -> c.configurationSource(corsConfigurationSource()))
            .headers(h -> h.frameOptions(f -> f.sameOrigin())) // consola H2 (perfil h2)
            // Se usan AntPathRequestMatcher porque la consola H2 registra un segundo servlet
            .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .exceptionHandling(e -> e.authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)))
            .authorizeHttpRequests(auth -> auth
                // Públicos
                .requestMatchers(antMatcher(HttpMethod.POST, "/api/auth/register"),
                        antMatcher(HttpMethod.POST, "/api/auth/login")).permitAll()
                .requestMatchers(antMatcher("/swagger-ui/**"), antMatcher("/swagger-ui.html"),
                        antMatcher("/v3/api-docs/**"), antMatcher("/error"),
                        antMatcher("/h2-console/**")).permitAll()
                .requestMatchers(antMatcher(HttpMethod.GET, "/api/recintos/**"),
                        antMatcher(HttpMethod.GET, "/api/eventos/**"),
                        antMatcher(HttpMethod.GET, "/api/avisos/**"),
                        antMatcher(HttpMethod.GET, "/api/rutas/oficiales/**"),
                        antMatcher(HttpMethod.GET, "/api/sync"),
                        antMatcher(HttpMethod.GET, "/api/salud"),
                        antMatcher(HttpMethod.GET, "/uploads/**")).permitAll()
                .requestMatchers(antMatcher(HttpMethod.POST, "/api/rutas/calcular")).permitAll()
                // El resto requiere token; los roles finos se validan con @PreAuthorize
                .anyRequest().authenticated())
            .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration cfg = new CorsConfiguration();
        cfg.setAllowedOriginPatterns(List.of("*"));
        cfg.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        cfg.setAllowedHeaders(List.of("*"));
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", cfg);
        return source;
    }
}
