package br.com.sigafm.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import br.com.sigafm.model.Secretaria;
import br.com.sigafm.repository.SecretariaRepository;
import br.com.sigafm.exception.RecursoNaoEncontradoException;

import java.util.*;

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
        return repository.findById(id).orElseThrow(() -> new RecursoNaoEncontradoException("Secretaria não encontrado: " + id));
    }

    public Secretaria salvar(Secretaria entidade) {
        return repository.save(entidade);
    }

    public void excluir(Long id) {
        repository.delete(buscar(id));
    }
}