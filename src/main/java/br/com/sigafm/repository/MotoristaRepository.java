package br.com.sigafm.repository;

import br.com.sigafm.model.Motorista;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface MotoristaRepository extends JpaRepository<Motorista, Long> {
    Optional<Motorista> findByCpf(String cpf);
    Optional<Motorista> findByNumeroCNH(String numeroCNH);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select m from Motorista m where m.id = :id")
    Optional<Motorista> buscarParaAtualizacao(@Param("id") Long id);
}
