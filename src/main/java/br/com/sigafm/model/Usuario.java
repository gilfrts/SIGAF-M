package br.com.sigafm.model;

import jakarta.persistence.*;
import br.com.sigafm.model.enums.EnumPerfil;

@Entity
@Table(name = "usuarios")
public class Usuario {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, unique = true)
    private String username;
    @Column(nullable = false)
    private String password;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EnumPerfil perfil;
    @Column(nullable = false)
    private boolean ativo = true;

    protected Usuario() {
    }

    public Usuario(String username, String password, EnumPerfil perfil) {
        this.username = username;
        this.password = password;
        this.perfil = perfil;
    }

    public void alterarSenhaHash(String hash) {
        if (hash == null || hash.isBlank()) throw new IllegalArgumentException("Hash inválido.");
        password = hash;
    }

    public void alterarNomeUsuario(String nomeUsuario) {
        if (nomeUsuario == null || nomeUsuario.isBlank())
            throw new IllegalArgumentException("Nome de usuário obrigatório.");
        this.username = nomeUsuario;
    }

    public void ativar() {
        ativo = true;
    }

    public void desativar() {
        ativo = false;
    }

    public void alterarPerfil(EnumPerfil p) {
        perfil = p;
    }

    public Long getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }

    public EnumPerfil getPerfil() {
        return perfil;
    }

    public boolean isAtivo() {
        return ativo;
    }
}
