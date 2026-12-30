package backend.karinitos.config;

import backend.karinitos.repository.UsuariosRepository;

import com.nimbusds.jose.jwk.source.ImmutableSecret;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.security.web.SecurityFilterChain;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;

import java.util.Base64;
import java.util.List;

@Configuration
public class SecurityConfig {

        // ==========================================
        // CIFRADO HASH DE CONTRASEÑAS
        // ==========================================

        @Bean
        public PasswordEncoder passwordEncoder() {

                return new BCryptPasswordEncoder();
        }

        // ==========================================
        // CLAVE SECRETA JWT
        // ==========================================

        @Bean
        public SecretKey jwtSecretKey(@Value("${app.jwt.secret}") String secret) {

                byte[] bytes = Base64.getDecoder().decode(secret);

                if (bytes.length < 32) {

                        throw new IllegalArgumentException(
                                        "La clave JWT debe tener al menos 32 bytes");
                }

                return new SecretKeySpec(bytes, "HmacSHA256");
        }

        // ==========================================
        // GENERADOR DE TOKENS JWT
        // ==========================================

        @Bean
        public JwtEncoder jwtEncoder(SecretKey secretKey) {

                return new NimbusJwtEncoder(new ImmutableSecret<>(secretKey));
        }

        // ==========================================
        // VALIDACIÓN DE TOKENS JWT
        // ==========================================

        @Bean
        public JwtDecoder jwtDecoder(SecretKey secretKey) {

                NimbusJwtDecoder decoder = NimbusJwtDecoder
                                .withSecretKey(secretKey)
                                .macAlgorithm(MacAlgorithm.HS256)
                                .build();

                decoder.setJwtValidator(
                                JwtValidators.createDefaultWithIssuer("karinitos-backend"));

                return decoder;
        }

        // ==========================================
        // CONFIGURACIÓN DE SEGURIDAD
        // ==========================================

        @Bean
        public SecurityFilterChain securityFilterChain(
                        HttpSecurity http,
                        UsuariosRepository usuariosRepository) throws Exception {

                return http

                                // Deshabilitar CSRF para la API JWT
                                .csrf(csrf -> csrf.disable())

                                // Sesiones sin estado
                                .sessionManagement(session -> session
                                                .sessionCreationPolicy(SessionCreationPolicy.STATELESS))

                                // Autorización de solicitudes
                                .authorizeHttpRequests(auth -> auth

                                                // Inicio de sesión
                                                .requestMatchers(
                                                                HttpMethod.POST,
                                                                "/api/auth/login")
                                                .permitAll()

                                                // Endpoints públicos de la tienda
                                                .requestMatchers(
                                                                HttpMethod.GET,

                                                                // Categorías
                                                                "/api/public/categorias",
                                                                "/api/public/categorias/{slug}",

                                                                // Productos
                                                                "/api/public/productos",
                                                                "/api/public/productos/destacados",
                                                                "/api/public/productos/categoria/{slug}",
                                                                "/api/public/productos/{slug}",

                                                                // Descuentos y promociones
                                                                "/api/public/ofertas",

                                                                // Colecciones comerciales
                                                                "/api/public/colecciones",
                                                                "/api/public/colecciones/{slug}"

                                                ).permitAll()

                                                // Todas las demás operaciones requieren autenticación
                                                .anyRequest().authenticated())

                                // Configuración de autenticación JWT
                                .oauth2ResourceServer(oauth2 -> oauth2.jwt(jwt -> jwt

                                                .jwtAuthenticationConverter(token -> {

                                                        String username = token.getSubject();

                                                        // Validar que el usuario exista y esté activo
                                                        if (username == null || username.isBlank()
                                                                        || usuariosRepository
                                                                                        .findByUsuarioAndActivoTrue(
                                                                                                        username)
                                                                                        .isEmpty()) {

                                                                throw new BadCredentialsException(
                                                                                "Usuario inactivo o inexistente");
                                                        }

                                                        return new JwtAuthenticationToken(token, List.of(), username);
                                                })))

                                .build();
        }
}
