package br.com.sigafm.model;

import jakarta.persistence.*;

import java.math.BigDecimal;

import br.com.sigafm.exception.QuilometragemInvalidaException;

@Entity
@Table(name = "veiculos")
@Inheritance(strategy = InheritanceType.JOINED)
@DiscriminatorColumn(name = "tipo_veiculo")
public abstract class Veiculo {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, unique = true, length = 10)
    private String placa;
    @Column(nullable = false)
    private String modelo;
    @Column(nullable = false)
    private String marca;
    @Column(nullable = false)
    private Integer anoFabricacao;
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal quilometragemAtual;
    @Column(nullable = false)
    private boolean disponivel = true;
    @Column(nullable = false)
    private boolean emManutencao = false;
    @Version
    private Long versao;

    protected Veiculo() {
    }

    protected Veiculo(String placa, String modelo, String marca, Integer anoFabricacao, BigDecimal quilometragemAtual) {
        this.placa = placa;
        this.modelo = modelo;
        this.marca = marca;
        this.anoFabricacao = anoFabricacao;
        this.quilometragemAtual = quilometragemAtual;
    }

    public abstract BigDecimal calcularCustoManutencaoPreventiva();

    public abstract boolean validarCompatibilidadeCNH(String categoriaCNH);

    public void atualizarQuilometragem(BigDecimal nova) {
        if (nova == null || nova.compareTo(quilometragemAtual) < 0)
            throw new QuilometragemInvalidaException("A quilometragem não pode ser reduzida.");
        quilometragemAtual = nova;
    }

    public void bloquear() {
        disponivel = false;
    }

    public void liberar() {
        if (!emManutencao) disponivel = true;
    }

    public void marcarEmManutencao() {
        emManutencao = true;
        bloquear();
    }

    /**
     * Só deve ser chamado pelo serviço após confirmar que não há outra OS aberta.
     */
    public void liberarManutencao() {
        emManutencao = false;
        liberar();
    }

    public void marcarIndisponivel() {
        bloquear();
    }

    public void marcarDisponivel() {
        liberar();
    }

    public Long getVersao() {
        return versao;
    }

    public Long getId() {
        return id;
    }

    public String getPlaca() {
        return placa;
    }

    public String getModelo() {
        return modelo;
    }

    public String getMarca() {
        return marca;
    }

    public Integer getAnoFabricacao() {
        return anoFabricacao;
    }

    public BigDecimal getQuilometragemAtual() {
        return quilometragemAtual;
    }

    public boolean isDisponivel() {
        return disponivel;
    }

    public boolean isEmManutencao() {
        return emManutencao;
    }
}
