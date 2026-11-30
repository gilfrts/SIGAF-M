package br.com.sigafm.config;

import br.com.sigafm.model.Usuario;
import br.com.sigafm.model.enums.EnumPerfil;
import br.com.sigafm.repository.UsuarioRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataInitializer {
    @Bean
    CommandLineRunner inicializarUsuarios(UsuarioRepository repo, PasswordEncoder encoder) {
        return args -> {
            if (repo.findByUsername("admin").isEmpty())
                repo.save(new Usuario("admin", encoder.encode("admin123"), EnumPerfil.ADMIN));
            if (repo.findByUsername("operador").isEmpty())
                repo.save(new Usuario("operador", encoder.encode("operador123"), EnumPerfil.OPERADOR));
        };
    }
}
