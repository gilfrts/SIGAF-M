package br.com.sigafm.service;

import br.com.sigafm.dto.usuario.UsuarioRequest;
import br.com.sigafm.dto.usuario.UsuarioResponse;
import br.com.sigafm.exception.RecursoNaoEncontradoException;
import br.com.sigafm.model.Usuario;
import br.com.sigafm.repository.UsuarioRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class UsuarioService {
    private final UsuarioRepository repository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(UsuarioRepository repository, PasswordEncoder passwordEncoder) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional(readOnly = true)
    public List<UsuarioResponse> listar() {
        return repository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public UsuarioResponse buscar(Long id) {
        return toResponse(obterEntidade(id));
    }

    public UsuarioResponse criar(UsuarioRequest request) {
        if (repository.findByUsername(request.nomeUsuario()).isPresent()) {
            throw new IllegalArgumentException("Já existe um usuário com esse nome.");
        }
        Usuario usuario = new Usuario(
                request.nomeUsuario(), passwordEncoder.encode(request.senha()), request.perfil());
        if (Boolean.FALSE.equals(request.ativo())) usuario.desativar();
        return toResponse(repository.save(usuario));
    }

    public UsuarioResponse atualizar(Long id, UsuarioRequest request) {
        Usuario usuario = obterEntidade(id);
        if (!usuario.getUsername().equals(request.nomeUsuario())
                && repository.findByUsername(request.nomeUsuario()).isPresent()) {
            throw new IllegalArgumentException("Já existe um usuário com esse nome.");
        }
        usuario.alterarNomeUsuario(request.nomeUsuario());
        usuario.alterarSenhaHash(passwordEncoder.encode(request.senha()));
        usuario.alterarPerfil(request.perfil());
        if (Boolean.FALSE.equals(request.ativo())) usuario.desativar();
        else usuario.ativar();
        return toResponse(repository.save(usuario));
    }

    public void desativar(Long id) {
        Usuario usuario = obterEntidade(id);
        usuario.desativar();
        repository.save(usuario);
    }

    private Usuario obterEntidade(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Usuário não encontrado: " + id));
    }

    private UsuarioResponse toResponse(Usuario usuario) {
        return new UsuarioResponse(usuario.getId(), usuario.getUsername(), usuario.getPerfil(), usuario.isAtivo());
    }
}
