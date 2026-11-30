package br.com.sigafm.model;

import jakarta.persistence.*;

import java.time.LocalDate;
import java.math.BigDecimal;

@Entity
@Table(name = "motoristas")
public class Motorista {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, unique = true, length = 14)
    private String cpf;
    @Column(nullable = false)
    private String nome;
    @Column(nullable = false, unique = true)
    private String numeroCNH;
    @Column(nullable = false, length = 2)
    private String categoriaCNH;
    @Column(nullable = false)
    private LocalDate dataValidadeCNH;
    @Column(nullable = false)
    private Integer pontuacaoCNH = 0;
    @Column(nullable = false)
    private boolean ocupado = false;
    @Version
    private Long versao;

    protected Motorista() {
    }

    public Motorista(String cpf, String nome, String numeroCNH, String categoria, LocalDate validade) {
        this.cpf = cpf;
        this.nome = nome;
        this.numeroCNH = numeroCNH;
        this.categoriaCNH = categoria;
        this.dataValidadeCNH = validade;
    }

    public boolean verificarValidadeCNH() {
        return dataValidadeCNH != null && !dataValidadeCNH.isBefore(LocalDate.now());
    }

    public boolean isAptoParaDirigir() {
        return verificarValidadeCNH();
    }

    public void adicionarPontos(Integer pontos) {
        if (pontos == null || pontos <= 0) throw new IllegalArgumentException("A pontuação deve ser positiva.");
        pontuacaoCNH += pontos;
    }

    public void ocupar() {
        if (ocupado) throw new IllegalStateException("Motorista já está ocupado.");
        ocupado = true;
    }

    public void marcarOcupado() {
        ocupar();
    }

    public void liberar() {
        ocupado = false;
    }

    public Long getId() {
        return id;
    }

    public String getCpf() {
        return cpf;
    }

    public String getNome() {
        return nome;
    }

    public String getNumeroCNH() {
        return numeroCNH;
    }

    public String getCategoriaCNH() {
        return categoriaCNH;
    }

    public LocalDate getDataValidadeCNH() {
        return dataValidadeCNH;
    }

    public Integer getPontuacaoCNH() {
        return pontuacaoCNH;
    }

    public boolean isOcupado() {
        return ocupado;
    }

    public Long getVersao() {
        return versao;
    }
}
