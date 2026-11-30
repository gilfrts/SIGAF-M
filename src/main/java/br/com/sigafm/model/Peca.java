package br.com.sigafm.model;

import jakarta.persistence.*;

import java.math.BigDecimal;

import br.com.sigafm.exception.EstoqueInsuficienteException;

@Entity
@Table(name = "pecas")
public class Peca {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, unique = true)
    private String codigo;
    @Column(nullable = false)
    private String descricao;
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal precoUnitario;
    @Column(nullable = false)
    private Integer quantidadeEstoque;
    @Version
    private Long versao;

    protected Peca() {
    }

    public Peca(String codigo, String descricao, BigDecimal preco, Integer estoque) {
        if (codigo == null || codigo.isBlank() || descricao == null || descricao.isBlank())
            throw new IllegalArgumentException("Código e descrição são obrigatórios.");
        if (preco == null || preco.signum() < 0 || estoque == null || estoque < 0)
            throw new IllegalArgumentException("Preço e estoque devem ser não negativos.");
        this.codigo = codigo;
        this.descricao = descricao;
        this.precoUnitario = preco;
        this.quantidadeEstoque = estoque;
    }

    public void diminuirEstoque(int qtd) {
        if (qtd <= 0 || qtd > quantidadeEstoque)
            throw new EstoqueInsuficienteException("Estoque insuficiente para a quantidade solicitada.");
        quantidadeEstoque -= qtd;
    }

    public void aumentarEstoque(int qtd) {
        if (qtd <= 0) throw new IllegalArgumentException("Quantidade deve ser positiva.");
        quantidadeEstoque += qtd;
    }

    public void retirarEstoque(int qtd) {
        diminuirEstoque(qtd);
    }

    public void adicionarEstoque(int qtd) {
        aumentarEstoque(qtd);
    }

    public Long getId() {
        return id;
    }

    public String getCodigo() {
        return codigo;
    }

    public String getDescricao() {
        return descricao;
    }

    public BigDecimal getPrecoUnitario() {
        return precoUnitario;
    }

    public BigDecimal getValorUnitario() {
        return precoUnitario;
    }

    public Integer getQuantidadeEstoque() {
        return quantidadeEstoque;
    }

    public Long getVersao() {
        return versao;
    }
}
