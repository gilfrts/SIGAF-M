package br.com.sigafm.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import br.com.sigafm.model.Motorista;
import br.com.sigafm.repository.MotoristaRepository;
import br.com.sigafm.exception.RecursoNaoEncontradoException;

import java.util.*;

@Service
@Transactional
public class MotoristaService {
    private final MotoristaRepository repository;

    public MotoristaService(MotoristaRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<Motorista> listar() {
        return repository.findAll();
    }

    @Transactional(readOnly = true)
    public Motorista buscar(Long id) {
        return repository.findById(id).orElseThrow(() -> new RecursoNaoEncontradoException("Motorista não encontrado: " + id));
    }

    public Motorista salvar(Motorista entidade) {
        return repository.save(entidade);
    }

    public void excluir(Long id) {
        repository.delete(buscar(id));
    }
}