
package backend.karinitos.config;

import backend.karinitos.repository.UsuariosRepository;

import com.nimbusds.jose.jwk.source.ImmutableSecret;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.*;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.security.web.SecurityFilterChain;

import java.util.Base64;

@SuppressWarnings("unused")
@Configuration
public class SecurityConfig {

        @Bean
        public PasswordEncoder passwordEncoder() {
                return new BCryptPasswordEncoder();
        }

        @Bean
        public SecretKey jwtSecretKey(
                        @Value("${app.jwt.secret}") String secret) {

                byte[] bytes = Base64.getDecoder().decode(secret);

                if (bytes.length < 32) {
                        throw new IllegalArgumentException(
                                        "La clave JWT debe tener al menos 32 bytes");
                }

                return new SecretKeySpec(bytes, "HmacSHA256");
        }

        @Bean
        public JwtEncoder jwtEncoder(SecretKey secretKey) {
                return new NimbusJwtEncoder(
                                new ImmutableSecret<>(secretKey));
        }

        @Bean
        public JwtDecoder jwtDecoder(SecretKey secretKey) {

                NimbusJwtDecoder decoder = NimbusJwtDecoder
                                .withSecretKey(secretKey)
                                .macAlgorithm(MacAlgorithm.HS256)
                                .build();

                decoder.setJwtValidator(
                                JwtValidators.createDefaultWithIssuer(
                                                "karinitos-backend"));

                return decoder;
        }

        @Bean
        public SecurityFilterChain securityFilterChain(
                        HttpSecurity http,
                        UsuariosRepository usuariosRepository) throws Exception {

                return http
                                .csrf(csrf -> csrf.disable())
                                .sessionManagement(session -> session.sessionCreationPolicy(
                                                SessionCreationPolicy.STATELESS))
                                .authorizeHttpRequests(auth -> auth

                                                // Autenticación
                                                .requestMatchers(HttpMethod.POST, "/api/auth/login").permitAll()

                                                // Categorías públicas
                                                .requestMatchers(
                                                                HttpMethod.GET,
                                                                "/api/public/categorias",
                                                                "/api/public/categorias/{slug}")
                                                .permitAll()

                                                // Productos públicos
                                                .requestMatchers(
                                                                HttpMethod.GET,
                                                                "/api/public/productos",
                                                                "/api/public/productos/destacados",
                                                                "/api/public/productos/categoria/{slug}",
                                                                "/api/public/productos/{slug}")
                                                .permitAll()

                                                // Resto de operaciones protegidas

                                                .requestMatchers(HttpMethod.GET, "/api/public/ofertas").permitAll()
                                                .anyRequest().authenticated())
                                
                                .oauth2ResourceServer(oauth2 -> oauth2.jwt(jwt -> jwt.jwtAuthenticationConverter(
                                                token -> {
                                                        String username = token.getSubject();

                                                        boolean activo = usuariosRepository
                                                                        .findByUsuarioAndActivoTrue(username)
                                                                        .isPresent();

                                                        if (!activo) {
                                                                throw new org.springframework.security.authentication.BadCredentialsException(
                                                                                "Usuario inactivo o inexistente");
                                                        }

                                                        return new org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken(
                                                                        token,
                                                                        java.util.List.of(),
                                                                        username);
                                                })))
                                .build();
        }
}