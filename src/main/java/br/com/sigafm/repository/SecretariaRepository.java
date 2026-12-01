package br.com.sigafm.repository;

import br.com.sigafm.model.Secretaria;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface SecretariaRepository extends JpaRepository<Secretaria, Long> {
    Optional<Secretaria> findByNomeIgnoreCase(String nome);
    Optional<Secretaria> findBySigla(String sigla);
}
