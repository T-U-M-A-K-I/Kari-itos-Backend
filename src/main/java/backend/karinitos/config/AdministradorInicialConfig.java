
package backend.karinitos.config;

import backend.karinitos.model.UsuariosModel;
import backend.karinitos.repository.UsuariosRepository;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.*;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class AdministradorInicialConfig {

    @Bean
    public CommandLineRunner crearAdministradorInicial(
            UsuariosRepository repository,
            PasswordEncoder passwordEncoder,
            @Value("${app.admin.usuario:}") String username,
            @Value("${app.admin.password:}") String password) {

        return args -> {

            if (repository.count() > 0) {
                return;
            }

            if (username.isBlank() || password.isBlank()) {
                throw new IllegalStateException(
                    "Configure las credenciales del administrador inicial"
                );
            }

            if (password.length() < 12) {
                throw new IllegalStateException(
                    "La contraseña inicial debe tener al menos 12 caracteres"
                );
            }

            UsuariosModel admin = UsuariosModel.builder()
                .nombre("Administrador")
                .usuario(username)
                .contrasenaHash(passwordEncoder.encode(password))
                .activo(true)
                .build();

            repository.save(admin);
        };
    }
}