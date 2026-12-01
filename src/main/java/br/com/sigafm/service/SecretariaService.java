package br.com.sigafm.service;

import br.com.sigafm.dto.secretaria.SecretariaRequest;
import br.com.sigafm.exception.RecursoNaoEncontradoException;
import br.com.sigafm.model.Secretaria;
import br.com.sigafm.repository.SecretariaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class SecretariaService {
    private final SecretariaRepository repository;

    public SecretariaService(SecretariaRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<Secretaria> listar() {
        return repository.findAll();
    }

    @Transactional(readOnly = true)
    public Secretaria buscar(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Secretaria não encontrada: " + id));
    }

    public Secretaria criar(SecretariaRequest request) {
        validarUnicidade(request.nome().trim(), request.sigla().trim().toUpperCase(), null);
        return repository.save(new Secretaria(request.nome().trim(), request.sigla().trim().toUpperCase(), request.centroCusto().trim()));
    }

    public Secretaria atualizar(Long id, SecretariaRequest request) {
        Secretaria existente = repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Secretaria não encontrada: " + id));
        String nome = request.nome().trim();
        String sigla = request.sigla().trim().toUpperCase();
        validarUnicidade(nome, sigla, id);
        existente.atualizarDados(nome, sigla, request.centroCusto());
        return repository.save(existente);
    }

    public void excluir(Long id) {
        repository.delete(buscar(id));
    }

    private void validarUnicidade(String nome, String sigla, Long idAtual) {
        repository.findByNomeIgnoreCase(nome).filter(s -> !s.getId().equals(idAtual)).ifPresent(s -> {
            throw new IllegalArgumentException("Já existe secretaria cadastrada com este nome.");
        });
        repository.findBySigla(sigla).filter(s -> !s.getId().equals(idAtual)).ifPresent(s -> {
            throw new IllegalArgumentException("Já existe secretaria cadastrada com esta sigla.");
        });
    }
}
