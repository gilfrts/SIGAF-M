package br.com.sigafm.service;

import br.com.sigafm.exception.RecursoNaoEncontradoException;
import br.com.sigafm.exception.ConflitoAgendamentoException;
import br.com.sigafm.model.OrdemServico;
import br.com.sigafm.model.Peca;
import br.com.sigafm.model.Veiculo;
import br.com.sigafm.model.enums.EnumEstadoOS;
import br.com.sigafm.repository.OrdemServicoRepository;
import br.com.sigafm.repository.PecaRepository;
import br.com.sigafm.repository.SolicitacaoViagemRepository;
import br.com.sigafm.model.enums.EnumStatusSolicitacao;
import br.com.sigafm.repository.VeiculoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@Transactional
public class OrdemServicoService {
    private static final List<EnumEstadoOS> TERMINAIS = List.of(EnumEstadoOS.CONCLUIDA, EnumEstadoOS.CANCELADA);
    private final OrdemServicoRepository ordens;
    private final VeiculoRepository veiculos;
    private final PecaRepository pecas;
    private final SolicitacaoViagemRepository solicitacoes;

    public OrdemServicoService(OrdemServicoRepository ordens, VeiculoRepository veiculos, PecaRepository pecas, SolicitacaoViagemRepository solicitacoes) {
        this.ordens = ordens;
        this.veiculos = veiculos;
        this.pecas = pecas;
        this.solicitacoes = solicitacoes;
    }

    @Transactional(readOnly = true)
    public List<OrdemServico> listar() {
        return ordens.findAll();
    }

    @Transactional(readOnly = true)
    public OrdemServico buscar(Long id) {
        return obter(id);
    }

    public OrdemServico abrir(Long veiculoId, String mecanico, String descricao, BigDecimal mao) {
        Veiculo v = veiculos.buscarParaAtualizacao(veiculoId).orElseThrow(() -> new RecursoNaoEncontradoException("Veículo não encontrado: " + veiculoId));
        // Uma OS pode coexistir com outras OS do mesmo veículo. A abertura é bloqueada
        // somente enquanto há uma viagem efetivamente em andamento.
        if (solicitacoes.existsByVeiculoIdAndStatusIn(veiculoId, List.of(EnumStatusSolicitacao.EM_ANDAMENTO))) {
            throw new ConflitoAgendamentoException("Não é possível abrir manutenção enquanto o veículo estiver em uma viagem.");
        }
        OrdemServico os = new OrdemServico(v, mecanico, descricao, mao);
        v.marcarEmManutencao();
        veiculos.save(v);
        return ordens.save(os);
    }

    public OrdemServico iniciarDiagnostico(Long id) {
        OrdemServico os = obterParaAtualizacao(id);
        os.iniciarDiagnostico();
        return ordens.save(os);
    }

    public OrdemServico aguardarPecas(Long id) {
        OrdemServico os = obterParaAtualizacao(id);
        os.aguardarPecas();
        return ordens.save(os);
    }

    public OrdemServico iniciarExecucao(Long id) {
        OrdemServico os = obterParaAtualizacao(id);
        os.iniciarExecucao();
        return ordens.save(os);
    }

    public OrdemServico adicionarPeca(Long osId, Long pecaId, Integer quantidade) {
        OrdemServico os = obterParaAtualizacao(osId);
        Peca p = pecas.buscarParaAtualizacao(pecaId).orElseThrow(() -> new RecursoNaoEncontradoException("Peça não encontrada: " + pecaId));
        os.adicionarPeca(p, quantidade);
        pecas.save(p);
        return ordens.save(os);
    }

    public OrdemServico concluir(Long id) {
        OrdemServico os = obterParaAtualizacao(id);
        os.concluir();
        ordens.saveAndFlush(os);
        liberarVeiculoSePossivel(os.getVeiculo());
        return os;
    }

    public OrdemServico cancelar(Long id) {
        OrdemServico os = obterParaAtualizacao(id);
        os.cancelar();
        ordens.saveAndFlush(os);
        liberarVeiculoSePossivel(os.getVeiculo());
        return os;
    }

    private void liberarVeiculoSePossivel(Veiculo v) {
        Veiculo gerenciado = veiculos.buscarParaAtualizacao(v.getId()).orElseThrow();
        if (!ordens.existsByVeiculoIdAndEstadoNotIn(v.getId(), TERMINAIS)) {
            gerenciado.liberarManutencao();
            veiculos.save(gerenciado);
        }
    }

    private OrdemServico obter(Long id) {
        return ordens.findById(id).orElseThrow(() -> new RecursoNaoEncontradoException("Ordem de serviço não encontrada: " + id));
    }

    private OrdemServico obterParaAtualizacao(Long id) {
        return ordens.buscarParaAtualizacao(id).orElseThrow(() -> new RecursoNaoEncontradoException("Ordem de serviço não encontrada: " + id));
    }
}
