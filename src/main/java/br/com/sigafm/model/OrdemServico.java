package br.com.sigafm.model;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

import br.com.sigafm.model.enums.EnumEstadoOS;
import br.com.sigafm.model.interfaces.CalculavelCusto;
import br.com.sigafm.exception.*;

@Entity
@Table(name = "ordens_servico")
public class OrdemServico implements CalculavelCusto {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(optional = false)
    private Veiculo veiculo;
    @Column(nullable = false)
    private String mecanicoResponsavel;
    @Column(nullable = false, length = 1000)
    private String descricaoProblema;
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal valorMaoDeObra = BigDecimal.ZERO;
    private LocalDateTime dataAbertura;
    private LocalDateTime dataFechamento;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EnumEstadoOS estado = EnumEstadoOS.CRIADA;
    @Version
    private Long versao;
    @OneToMany(mappedBy = "ordemServico", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ItemPecaOS> itens = new ArrayList<>();

    protected OrdemServico() {
    }

    public OrdemServico(Veiculo v, String mecanico, String problema, BigDecimal mao) {
        veiculo = v;
        mecanicoResponsavel = mecanico;
        descricaoProblema = problema;
        valorMaoDeObra = mao == null ? BigDecimal.ZERO : mao;
        dataAbertura = LocalDateTime.now();
        v.marcarEmManutencao();
    }

    public void iniciarDiagnostico() {
        avancarEstado(EnumEstadoOS.EM_DIAGNOSTICO);
    }

    public void aguardarPecas() {
        avancarEstado(EnumEstadoOS.AGUARDANDO_PECAS);
    }

    public void iniciarExecucao() {
        avancarEstado(EnumEstadoOS.EM_EXECUCAO);
    }

    public void cancelar() {
        if (estado == EnumEstadoOS.CONCLUIDA || estado == EnumEstadoOS.CANCELADA)
            throw new TransicaoEstadoInvalidaException("Ordem encerrada.");
        avancarEstado(EnumEstadoOS.CANCELADA);
        dataFechamento = LocalDateTime.now();
    }

    public void adicionarPeca(Peca p, int qtd) {
        if (estado != EnumEstadoOS.EM_DIAGNOSTICO && estado != EnumEstadoOS.AGUARDANDO_PECAS && estado != EnumEstadoOS.EM_EXECUCAO)
            throw new TransicaoEstadoInvalidaException("Não é permitido incluir peça neste estado.");
        p.diminuirEstoque(qtd);
        itens.add(new ItemPecaOS(p, qtd, p.getPrecoUnitario(), this));
    }

    public BigDecimal calcularCustoTotal() {
        return itens.stream().map(ItemPecaOS::calcularSubtotal).reduce(valorMaoDeObra, BigDecimal::add);
    }

    public void concluir() {
        if (estado != EnumEstadoOS.EM_EXECUCAO)
            throw new TransicaoEstadoInvalidaException("A ordem precisa estar em execução.");
        if (mecanicoResponsavel == null || mecanicoResponsavel.isBlank())
            throw new OrdemServicoIncompletaException("Responsável técnico obrigatório.");
        avancarEstado(EnumEstadoOS.CONCLUIDA);
        dataFechamento = LocalDateTime.now();
    }

    private void avancarEstado(EnumEstadoOS novo) {
        boolean ok = switch (estado) {
            case CRIADA -> novo == EnumEstadoOS.EM_DIAGNOSTICO || novo == EnumEstadoOS.CANCELADA;
            case EM_DIAGNOSTICO ->
                    novo == EnumEstadoOS.AGUARDANDO_PECAS || novo == EnumEstadoOS.EM_EXECUCAO || novo == EnumEstadoOS.CANCELADA;
            case AGUARDANDO_PECAS -> novo == EnumEstadoOS.EM_EXECUCAO || novo == EnumEstadoOS.CANCELADA;
            case EM_EXECUCAO ->
                    novo == EnumEstadoOS.AGUARDANDO_PECAS || novo == EnumEstadoOS.CONCLUIDA || novo == EnumEstadoOS.CANCELADA;
            default -> false;
        };
        if (!ok) throw new TransicaoEstadoInvalidaException("Transição inválida: " + estado + " -> " + novo);
        estado = novo;
    }

    public Long getId() {
        return id;
    }

    public Long getVersao() {
        return versao;
    }

    public Veiculo getVeiculo() {
        return veiculo;
    }

    public String getMecanicoResponsavel() {
        return mecanicoResponsavel;
    }

    public String getNomeResponsavel() {
        return mecanicoResponsavel;
    }

    public String getDescricaoProblema() {
        return descricaoProblema;
    }

    public BigDecimal getValorMaoDeObra() {
        return valorMaoDeObra;
    }

    public LocalDateTime getDataAbertura() {
        return dataAbertura;
    }

    public LocalDateTime getDataFechamento() {
        return dataFechamento;
    }

    public LocalDateTime getDataConclusao() {
        return dataFechamento;
    }

    public EnumEstadoOS getEstado() {
        return estado;
    }

    public List<ItemPecaOS> getItens() {
        return Collections.unmodifiableList(itens);
    }
}
