package br.com.sigafm.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import br.com.sigafm.model.RegistroViagem;

import java.util.*;

public interface RegistroViagemRepository extends JpaRepository<RegistroViagem, Long> {
}