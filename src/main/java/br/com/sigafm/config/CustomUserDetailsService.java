package br.com.sigafm.config;

import br.com.sigafm.repository.UsuarioRepository;
import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;

@Service
public class CustomUserDetailsService implements UserDetailsService {
    private final UsuarioRepository repo;

    public CustomUserDetailsService(UsuarioRepository repo) {
        this.repo = repo;
    }

    public UserDetails loadUserByUsername(String username) {
        var u = repo.findByUsername(username).orElseThrow(() -> new UsernameNotFoundException("Usuário não encontrado"));
        return User.withUsername(u.getUsername()).password(u.getPassword()).roles(u.getPerfil().name()).disabled(!u.isAtivo()).build();
    }
}
