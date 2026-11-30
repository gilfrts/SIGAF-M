package br.com.sigafm.repository;

import br.com.sigafm.model.Abastecimento;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.Optional;

public interface AbastecimentoRepository extends JpaRepository<Abastecimento, Long> {
    Optional<Abastecimento> findTopByVeiculoIdAndDataHoraBeforeOrderByDataHoraDesc(Long veiculoId, LocalDateTime dataHora);

    Optional<Abastecimento> findTopByVeiculoIdOrderByDataHoraDesc(Long veiculoId);
}
