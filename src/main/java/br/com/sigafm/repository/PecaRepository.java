package br.com.sigafm.repository;

import br.com.sigafm.model.Peca;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface PecaRepository extends JpaRepository<Peca, Long> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from Peca p where p.id = :id")
    Optional<Peca> buscarParaAtualizacao(@Param("id") Long id);
}
