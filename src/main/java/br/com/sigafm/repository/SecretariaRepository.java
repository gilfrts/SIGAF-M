package br.com.sigafm.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import br.com.sigafm.model.Secretaria;

import java.util.*;

public interface SecretariaRepository extends JpaRepository<Secretaria, Long> {
}