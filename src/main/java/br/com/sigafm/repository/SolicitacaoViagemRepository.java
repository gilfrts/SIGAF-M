package br.com.sigafm.repository;

import br.com.sigafm.model.SolicitacaoViagem;
import br.com.sigafm.model.enums.EnumStatusSolicitacao;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

public interface SolicitacaoViagemRepository extends JpaRepository<SolicitacaoViagem, Long> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from SolicitacaoViagem s where s.id = :id")
    java.util.Optional<SolicitacaoViagem> buscarParaAtualizacao(@Param("id") Long id);

    @Query("select count(s) > 0 from SolicitacaoViagem s " +
            "where s.veiculo.id = :veiculoId and s.id <> :ignorarId " +
            "and s.status in :estados and s.dataHoraPrevistaSaida < :retorno " +
            "and s.dataHoraPrevistaRetorno > :saida")
    boolean existeConflitoVeiculo(@Param("veiculoId") Long veiculoId,
                                  @Param("ignorarId") Long ignorarId,
                                  @Param("estados") Collection<EnumStatusSolicitacao> estados,
                                  @Param("saida") LocalDateTime saida,
                                  @Param("retorno") LocalDateTime retorno);

    @Query("select count(s) > 0 from SolicitacaoViagem s " +
            "where s.motorista.id = :motoristaId and s.id <> :ignorarId " +
            "and s.status in :estados and s.dataHoraPrevistaSaida < :retorno " +
            "and s.dataHoraPrevistaRetorno > :saida")
    boolean existeConflitoMotorista(@Param("motoristaId") Long motoristaId,
                                    @Param("ignorarId") Long ignorarId,
                                    @Param("estados") Collection<EnumStatusSolicitacao> estados,
                                    @Param("saida") LocalDateTime saida,
                                    @Param("retorno") LocalDateTime retorno);

    List<SolicitacaoViagem> findByStatusIn(Collection<EnumStatusSolicitacao> estados);

    boolean existsByVeiculoIdAndStatusIn(Long veiculoId, Collection<EnumStatusSolicitacao> estados);
}
