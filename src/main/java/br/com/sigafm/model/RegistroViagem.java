package br.com.sigafm.model;

import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonIgnore;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import br.com.sigafm.exception.QuilometragemInvalidaException;

@Entity
@Table(name = "registros_viagem")
public class RegistroViagem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @JsonIgnore
    @OneToOne(optional = false)
    @JoinColumn(name = "solicitacao_id", unique = true)
    private SolicitacaoViagem solicitacao;
    @Column(nullable = false)
    private LocalDateTime dataHoraSaidaReal;
    private LocalDateTime dataHoraRetornoReal;
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal quilometragemInicial;
    @Column(precision = 12, scale = 2)
    private BigDecimal quilometragemFinal;
    @Column(length = 1000)
    private String observacoesDanos;

    protected RegistroViagem() {
    }

    public RegistroViagem(SolicitacaoViagem s, BigDecimal km, LocalDateTime saida) {
        solicitacao = s;
        quilometragemInicial = km;
        dataHoraSaidaReal = saida;
    }

    public void finalizarViagem(BigDecimal kmFinal, String observacoes) {
        if (dataHoraRetornoReal != null) throw new IllegalStateException("Viagem já finalizada.");
        if (kmFinal == null || kmFinal.compareTo(quilometragemInicial) < 0)
            throw new QuilometragemInvalidaException("Quilometragem final inválida.");
        quilometragemFinal = kmFinal;
        dataHoraRetornoReal = LocalDateTime.now();
        observacoesDanos = observacoes;
    }

    public BigDecimal calcularDistanciaPercorrida() {
        if (quilometragemFinal == null) throw new IllegalStateException("Viagem ainda não finalizada.");
        return quilometragemFinal.subtract(quilometragemInicial);
    }

    public Long getId() {
        return id;
    }

    public LocalDateTime getDataHoraSaidaReal() {
        return dataHoraSaidaReal;
    }

    public LocalDateTime getDataHoraRetornoReal() {
        return dataHoraRetornoReal;
    }

    public String getObservacoesDanos() {
        return observacoesDanos;
    }

    public BigDecimal getQuilometragemInicial() {
        return quilometragemInicial;
    }

    public BigDecimal getQuilometragemSaida() {
        return quilometragemInicial;
    }

    public BigDecimal getQuilometragemFinal() {
        return quilometragemFinal;
    }

    public BigDecimal getQuilometragemRetorno() {
        return quilometragemFinal;
    }

    public SolicitacaoViagem getSolicitacao() {
        return solicitacao;
    }
}
