package br.com.sigafm.service;

import br.com.sigafm.exception.*;
import br.com.sigafm.model.*;
import br.com.sigafm.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class AbastecimentoService {
    private final AbastecimentoRepository abastecimentos;
    private final VeiculoRepository veiculos;
    private final MotoristaRepository motoristas;

    public AbastecimentoService(AbastecimentoRepository a, VeiculoRepository v, MotoristaRepository m) {
        abastecimentos = a;
        veiculos = v;
        motoristas = m;
    }

    @Transactional(readOnly = true)
    public List<Abastecimento> listar() {
        return abastecimentos.findAll();
    }

    @Transactional(readOnly = true)
    public Abastecimento buscar(Long id) {
        return obter(id);
    }

    public Abastecimento registrar(Long veiculoId, Long motoristaId, String posto, LocalDateTime data, BigDecimal litros, BigDecimal valor, BigDecimal km) {
        Veiculo v = veiculos.buscarParaAtualizacao(veiculoId).orElseThrow(() -> new RecursoNaoEncontradoException("Veículo não encontrado: " + veiculoId));
        Motorista m = motoristas.findById(motoristaId).orElseThrow(() -> new RecursoNaoEncontradoException("Motorista não encontrado: " + motoristaId));
        if (data == null || data.isAfter(LocalDateTime.now()))
            throw new IllegalArgumentException("Data do abastecimento inválida.");
        if (km == null || km.compareTo(v.getQuilometragemAtual()) < 0)
            throw new QuilometragemInvalidaException("A quilometragem do abastecimento não pode ser inferior à registrada no veículo.");
        abastecimentos.findTopByVeiculoIdOrderByDataHoraDesc(veiculoId).ifPresent(anterior -> {
            if (!data.isAfter(anterior.getDataHora()))
                throw new IllegalArgumentException("O abastecimento deve ser posterior ao último registro do veículo.");
            if (km.compareTo(anterior.getQuilometragem()) <= 0)
                throw new QuilometragemInvalidaException("A quilometragem deve ser superior à do abastecimento anterior.");
        });
        Abastecimento novo = new Abastecimento(v, m, posto, data, litros, valor, km);
        v.atualizarQuilometragem(km);
        veiculos.save(v);
        return abastecimentos.save(novo);
    }

    @Transactional(readOnly = true)
    public BigDecimal calcularConsumoMedio(Long abastecimentoId) {
        Abastecimento atual = obter(abastecimentoId);
        Abastecimento anterior = abastecimentos.findTopByVeiculoIdAndDataHoraBeforeOrderByDataHoraDesc(
                atual.getVeiculo().getId(), atual.getDataHora()).orElseThrow(() -> new IllegalStateException("Não existe abastecimento anterior para este veículo."));
        return atual.calcularConsumoMedio(anterior.getQuilometragem());
    }

    private Abastecimento obter(Long id) {
        return abastecimentos.findById(id).orElseThrow(() -> new RecursoNaoEncontradoException("Abastecimento não encontrado: " + id));
    }
}
