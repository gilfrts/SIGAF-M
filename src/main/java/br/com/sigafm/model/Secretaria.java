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
