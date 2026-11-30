package br.com.sigafm.service;

import br.com.sigafm.exception.*;
import br.com.sigafm.model.*;
import br.com.sigafm.model.enums.EnumEstadoOS;
import br.com.sigafm.model.enums.EnumStatusSolicitacao;
import br.com.sigafm.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class SolicitacaoViagemService {
    private static final List<EnumStatusSolicitacao> ESTADOS_QUE_RESERVAM =
            List.of(EnumStatusSolicitacao.APROVADA, EnumStatusSolicitacao.EM_ANDAMENTO);
    private static final List<EnumEstadoOS> ESTADOS_TERMINAIS_OS =
            List.of(EnumEstadoOS.CONCLUIDA, EnumEstadoOS.CANCELADA);

    private final SolicitacaoViagemRepository solicitacoes;
    private final VeiculoRepository veiculos;
    private final MotoristaRepository motoristas;
    private final OrdemServicoRepository ordens;
    private final RegistroViagemRepository registros;
    private final SecretariaRepository secretarias;

    public SolicitacaoViagemService(SolicitacaoViagemRepository solicitacoes, VeiculoRepository veiculos,
                                    MotoristaRepository motoristas, OrdemServicoRepository ordens,
                                    RegistroViagemRepository registros, SecretariaRepository secretarias) {
        this.solicitacoes = solicitacoes;
        this.veiculos = veiculos;
        this.motoristas = motoristas;
        this.ordens = ordens;
        this.registros = registros;
        this.secretarias = secretarias;
    }

    @Transactional(readOnly = true)
    public List<SolicitacaoViagem> listar() {
        return solicitacoes.findAll();
    }

    @Transactional(readOnly = true)
    public SolicitacaoViagem buscar(Long id) {
        return obter(id);
    }

    public SolicitacaoViagem criar(Long secretariaId, java.time.LocalDateTime saida,
                                   java.time.LocalDateTime retorno, String destino,
                                   String finalidade, Integer passageiros) {
        Secretaria secretaria = secretarias.findById(secretariaId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Secretaria não encontrada: " + secretariaId));
        SolicitacaoViagem entidade = new SolicitacaoViagem(saida, retorno, destino, finalidade, passageiros, secretaria);
        return solicitacoes.save(entidade);
    }

    @PreAuthorize("hasRole('ADMIN')")
    public SolicitacaoViagem aprovar(Long id) {
        SolicitacaoViagem s = obterParaAtualizacao(id);
        s.aprovar();
        return solicitacoes.save(s);
    }

    @PreAuthorize("hasRole('ADMIN')")
    public SolicitacaoViagem rejeitar(Long id) {
        SolicitacaoViagem s = obterParaAtualizacao(id);
        s.rejeitar();
        return solicitacoes.save(s);
    }

    public SolicitacaoViagem cancelar(Long id) {
        SolicitacaoViagem s = obterParaAtualizacao(id);
        if (s.getStatus() == EnumStatusSolicitacao.EM_ANDAMENTO)
            throw new TransicaoEstadoInvalidaException("Uma viagem iniciada deve ser finalizada, não cancelada.");
        s.cancelar();
        return solicitacoes.save(s);
    }

    public SolicitacaoViagem alocar(Long solicitacaoId, Long veiculoId, Long motoristaId) {
        SolicitacaoViagem s = obterParaAtualizacao(solicitacaoId);
        Veiculo v = veiculos.buscarParaAtualizacao(veiculoId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Veículo não encontrado: " + veiculoId));
        Motorista m = motoristas.buscarParaAtualizacao(motoristaId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Motorista não encontrado: " + motoristaId));
        if (v.isEmManutencao() || ordens.existsByVeiculoIdAndEstadoNotIn(v.getId(), ESTADOS_TERMINAIS_OS))
            throw new VeiculoEmManutencaoException("Veículo possui ordem de serviço aberta ou está em manutenção.");
        if (!v.isDisponivel()) throw new IllegalStateException("Veículo indisponível.");
        if (m.isOcupado()) throw new ConflitoAgendamentoException("Motorista já está ocupado em outra viagem.");
        if (!m.isAptoParaDirigir()) throw new CNHVencidaException("A CNH do motorista está vencida ou inválida.");
        if (!v.validarCompatibilidadeCNH(m.getCategoriaCNH()))
            throw new CNHIncompativelException("A categoria da CNH não é compatível com o veículo.");
        int capacidade = capacidadePassageiros(v);
        if (capacidade > 0 && s.getQuantidadePassageiros() > capacidade)
            throw new IllegalArgumentException("A quantidade de passageiros excede a capacidade do veículo.");
        if (s.getId() == null) throw new IllegalStateException("Salve a solicitação antes de alocar recursos.");
        if (solicitacoes.existeConflitoVeiculo(v.getId(), s.getId(), ESTADOS_QUE_RESERVAM,
                s.getDataHoraPrevistaSaida(), s.getDataHoraPrevistaRetorno()))
            throw new ConflitoAgendamentoException("Veículo já possui viagem em horário conflitante.");
        if (solicitacoes.existeConflitoMotorista(m.getId(), s.getId(), ESTADOS_QUE_RESERVAM,
                s.getDataHoraPrevistaSaida(), s.getDataHoraPrevistaRetorno()))
            throw new ConflitoAgendamentoException("Motorista já possui viagem em horário conflitante.");
        s.alocarRecursos(v, m);
        return solicitacoes.save(s);
    }

    public RegistroViagem iniciar(Long id) {
        SolicitacaoViagem s = obterParaAtualizacao(id);
        if (s.getVeiculo() == null || s.getMotorista() == null)
            throw new IllegalStateException("Alocação de veículo e motorista obrigatória.");
        Veiculo v = veiculos.buscarParaAtualizacao(s.getVeiculo().getId()).orElseThrow();
        Motorista m = motoristas.buscarParaAtualizacao(s.getMotorista().getId()).orElseThrow();
        if (v.isEmManutencao() || !v.isDisponivel())
            throw new VeiculoEmManutencaoException("Veículo não está disponível para iniciar a viagem.");
        if (m.isOcupado()) throw new ConflitoAgendamentoException("Motorista já está em outra viagem.");
        if (!m.isAptoParaDirigir()) throw new CNHVencidaException("A CNH do motorista está vencida ou inválida.");
        if (!v.validarCompatibilidadeCNH(m.getCategoriaCNH()))
            throw new CNHIncompativelException("CNH incompatível com o veículo.");
        RegistroViagem registro = s.iniciarViagem();
        v.bloquear();
        m.ocupar();
        veiculos.save(v);
        motoristas.save(m);
        solicitacoes.save(s);
        registros.save(registro);
        return registro;
    }

    public SolicitacaoViagem finalizar(Long id, java.math.BigDecimal kmRetorno, String observacoes) {
        SolicitacaoViagem s = obterParaAtualizacao(id);
        if (s.getRegistro() == null || s.getVeiculo() == null || s.getMotorista() == null)
            throw new IllegalStateException("A solicitação não possui viagem iniciada corretamente.");
        Veiculo v = veiculos.buscarParaAtualizacao(s.getVeiculo().getId()).orElseThrow();
        Motorista m = motoristas.buscarParaAtualizacao(s.getMotorista().getId()).orElseThrow();
        RegistroViagem registro = s.getRegistro();
        registro.finalizarViagem(kmRetorno, observacoes);
        v.atualizarQuilometragem(kmRetorno);
        s.concluirViagem();
        m.liberar();
        if (!ordens.existsByVeiculoIdAndEstadoNotIn(v.getId(), ESTADOS_TERMINAIS_OS)) v.liberar();
        registros.save(registro);
        veiculos.save(v);
        motoristas.save(m);
        return solicitacoes.save(s);
    }

    private int capacidadePassageiros(Veiculo v) {
        if (v instanceof CarroPasseio carro) return carro.getCapacidadePassageiros();
        // O UML atual não define capacidade de passageiros para caminhões ou ambulâncias.
        // A validação quantitativa é aplicada aos tipos que possuem esse atributo no domínio.
        return Integer.MAX_VALUE;
    }

    private SolicitacaoViagem obter(Long id) {
        return solicitacoes.findById(id).orElseThrow(() -> new RecursoNaoEncontradoException("Solicitação não encontrada: " + id));
    }

    private SolicitacaoViagem obterParaAtualizacao(Long id) {
        return solicitacoes.buscarParaAtualizacao(id).orElseThrow(() -> new RecursoNaoEncontradoException("Solicitação não encontrada: " + id));
    }
}
