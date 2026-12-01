package br.com.sigafm.model;

import jakarta.persistence.*;

@Entity
@Table(name = "secretarias")
public class Secretaria {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, unique = true)
    private String nome;
    @Column(nullable = false, unique = true, length = 20)
    private String sigla;
    @Column(nullable = false)
    private String centroCusto;

    protected Secretaria() {
    }

    public Secretaria(String nome, String sigla, String centro) {
        this.nome = nome;
        this.sigla = sigla;
        this.centroCusto = centro;
    }

    public void atualizarDados(String nome, String sigla, String centroCusto) {
        if (nome == null || nome.isBlank() || sigla == null || sigla.isBlank()
                || centroCusto == null || centroCusto.isBlank()) {
            throw new IllegalArgumentException("Nome, sigla e centro de custo são obrigatórios.");
        }
        this.nome = nome.trim();
        this.sigla = sigla.trim().toUpperCase();
        this.centroCusto = centroCusto.trim();
    }

    public Long getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public String getSigla() {
        return sigla;
    }

    public String getCentroCusto() {
        return centroCusto;
    }
}
