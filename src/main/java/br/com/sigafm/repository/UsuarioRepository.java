package br.com.sigafm.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import br.com.sigafm.model.Usuario;

import java.util.*;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
    Optional<Usuario> findByUsername(String username);
}