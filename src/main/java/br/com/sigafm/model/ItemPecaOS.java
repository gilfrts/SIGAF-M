package br.com.sigafm.model;

import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonIgnore;

import java.math.BigDecimal;

@Entity
@Table(name = "itens_peca_os")
public class ItemPecaOS {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(optional = false)
    private Peca peca;
    @Column(nullable = false)
    private Integer quantidade;
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal precoUnitarioSnapshot;
    @JsonIgnore
    @ManyToOne(optional = false)
    private OrdemServico ordemServico;

    protected ItemPecaOS() {
    }

    public ItemPecaOS(Peca peca, int qtd, BigDecimal preco, OrdemServico os) {
        this.peca = peca;
        quantidade = qtd;
        precoUnitarioSnapshot = preco;
        ordemServico = os;
    }

    public BigDecimal calcularSubtotal() {
        return precoUnitarioSnapshot.multiply(BigDecimal.valueOf(quantidade));
    }

    public Long getId() {
        return id;
    }

    public Peca getPeca() {
        return peca;
    }

    public Integer getQuantidade() {
        return quantidade;
    }

    public BigDecimal getPrecoUnitarioSnapshot() {
        return precoUnitarioSnapshot;
    }

    public BigDecimal getValorUnitario() {
        return precoUnitarioSnapshot;
    }
}
