
package br.com.sicapet.api.config;
import br.com.sicapet.api.entity.PerfilUsuario;
import br.com.sicapet.api.entity.Usuario;
import br.com.sicapet.api.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class AdminInitializer {

    @Bean
    CommandLineRunner criarAdministrador(
            UsuarioRepository repository,
            PasswordEncoder passwordEncoder,
            @Value("${sicapet.admin.nome:Administrador}") String nome,
            @Value("${sicapet.admin.email:}") String email,
            @Value("${sicapet.admin.senha:}") String senha) {

        return args -> {
            if (email.isBlank() || senha.isBlank()) {
                System.out.println(
                    "Administrador não criado: configure as variáveis SICAPET_ADMIN_EMAIL e SICAPET_ADMIN_PASSWORD."
                );
                return;
            }

            if (!repository.existsByEmail(email)) {
                Usuario admin = new Usuario(
                    nome,
                    email,
                    passwordEncoder.encode(senha)
                );
                admin.setPerfil(PerfilUsuario.ADMIN);

                repository.save(admin);
                System.out.println("Administrador inicial criado.");
            }
        };
    }
}
