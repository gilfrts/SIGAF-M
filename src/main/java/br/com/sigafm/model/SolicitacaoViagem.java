package br.com.sigafm.model;

import jakarta.persistence.*;

import java.time.LocalDateTime;

import br.com.sigafm.model.enums.EnumStatusSolicitacao;
import br.com.sigafm.exception.TransicaoEstadoInvalidaException;

@Entity
@Table(name = "solicitacoes_viagem")
public class SolicitacaoViagem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, updatable = false)
    private LocalDateTime dataSolicitacao = LocalDateTime.now();
    @Column(nullable = false)
    private LocalDateTime dataHoraPrevistaSaida;
    @Column(nullable = false)
    private LocalDateTime dataHoraPrevistaRetorno;
    @Column(nullable = false)
    private String destino;
    @Column(nullable = false, length = 500)
    private String finalidade;
    @Column(nullable = false)
    private Integer quantidadePassageiros;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EnumStatusSolicitacao status = EnumStatusSolicitacao.PENDENTE;
    @ManyToOne(optional = false)
    private Secretaria secretaria;
    @ManyToOne
    private Veiculo veiculo;
    @ManyToOne
    private Motorista motorista;
    @OneToOne(mappedBy = "solicitacao", cascade = CascadeType.ALL, orphanRemoval = true)
    private RegistroViagem registro;

    protected SolicitacaoViagem() {
    }

    public SolicitacaoViagem(LocalDateTime saida, LocalDateTime retorno, String destino, String finalidade, Integer passageiros, Secretaria secretaria) {
        if (retorno == null || saida == null || !retorno.isAfter(saida))
            throw new IllegalArgumentException("O retorno previsto deve ser posterior à saída.");
        this.dataHoraPrevistaSaida = saida;
        this.dataHoraPrevistaRetorno = retorno;
        this.destino = destino;
        this.finalidade = finalidade;
        if (passageiros == null || passageiros < 1)
            throw new IllegalArgumentException("A quantidade de passageiros deve ser positiva.");
        if (destino == null || destino.isBlank() || finalidade == null || finalidade.isBlank())
            throw new IllegalArgumentException("Destino e finalidade são obrigatórios.");
        this.quantidadePassageiros = passageiros;
        this.secretaria = secretaria;
    }

    public void aprovar() {
        exigir(EnumStatusSolicitacao.PENDENTE);
        status = EnumStatusSolicitacao.APROVADA;
    }

    public void rejeitar() {
        exigir(EnumStatusSolicitacao.PENDENTE);
        status = EnumStatusSolicitacao.REJEITADA;
    }

    public void cancelar() {
        if (status != EnumStatusSolicitacao.PENDENTE && status != EnumStatusSolicitacao.APROVADA)
            throw new TransicaoEstadoInvalidaException("Solicitação não pode ser cancelada neste estado.");
        status = EnumStatusSolicitacao.CANCELADA;
    }

    public void alocarRecursos(Veiculo v, Motorista m) {
        exigir(EnumStatusSolicitacao.APROVADA);
        if (v == null || m == null) throw new IllegalArgumentException("Veículo e motorista são obrigatórios.");
        this.veiculo = v;
        this.motorista = m;
    }

    public RegistroViagem iniciarViagem() {
        exigir(EnumStatusSolicitacao.APROVADA);
        if (veiculo == null || motorista == null)
            throw new IllegalStateException("A solicitação precisa de veículo e motorista.");
        if (registro != null) throw new IllegalStateException("Já existe registro para esta solicitação.");
        registro = new RegistroViagem(this, veiculo.getQuilometragemAtual(), LocalDateTime.now());
        status = EnumStatusSolicitacao.EM_ANDAMENTO;
        return registro;
    }

    public void concluirViagem() {
        exigir(EnumStatusSolicitacao.EM_ANDAMENTO);
        if (registro == null || registro.getDataHoraRetornoReal() == null)
            throw new IllegalStateException("O registro da viagem precisa ser finalizado.");
        status = EnumStatusSolicitacao.CONCLUIDA;
    }

    private void exigir(EnumStatusSolicitacao esperado) {
        if (status != esperado) throw new TransicaoEstadoInvalidaException("Estado atual incompatível: " + status);
    }

    public Long getId() {
        return id;
    }

    public LocalDateTime getDataSolicitacao() {
        return dataSolicitacao;
    }

    public LocalDateTime getDataHoraPrevistaSaida() {
        return dataHoraPrevistaSaida;
    }

    public LocalDateTime getDataHoraPrevistaRetorno() {
        return dataHoraPrevistaRetorno;
    }

    public LocalDateTime getDataHoraSaidaPrevista() {
        return dataHoraPrevistaSaida;
    }

    public LocalDateTime getDataHoraRetornoPrevista() {
        return dataHoraPrevistaRetorno;
    }

    public String getDestino() {
        return destino;
    }

    public String getFinalidade() {
        return finalidade;
    }

    public Integer getQuantidadePassageiros() {
        return quantidadePassageiros;
    }

    public EnumStatusSolicitacao getStatus() {
        return status;
    }

    public Secretaria getSecretaria() {
        return secretaria;
    }

    public Veiculo getVeiculo() {
        return veiculo;
    }

    public Motorista getMotorista() {
        return motorista;
    }

    public RegistroViagem getRegistro() {
        return registro;
    }
}
