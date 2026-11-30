package br.com.sigafm.repository;

import br.com.sigafm.model.OrdemServico;
import br.com.sigafm.model.enums.EnumEstadoOS;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface OrdemServicoRepository extends JpaRepository<OrdemServico, Long> {
    List<OrdemServico> findByVeiculoIdAndEstadoNotIn(Long veiculoId, Collection<EnumEstadoOS> estados);

    boolean existsByVeiculoIdAndEstadoNotIn(Long veiculoId, Collection<EnumEstadoOS> estados);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select os from OrdemServico os where os.id = :id")
    Optional<OrdemServico> buscarParaAtualizacao(@Param("id") Long id);
}
