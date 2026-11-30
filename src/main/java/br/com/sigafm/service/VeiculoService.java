package br.com.sigafm.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import br.com.sigafm.model.Veiculo;
import br.com.sigafm.repository.VeiculoRepository;
import br.com.sigafm.exception.RecursoNaoEncontradoException;

import java.util.*;

@Service
@Transactional
public class VeiculoService {
    private final VeiculoRepository repository;

    public VeiculoService(VeiculoRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<Veiculo> listar() {
        return repository.findAll();
    }

    @Transactional(readOnly = true)
    public Veiculo buscar(Long id) {
        return repository.findById(id).orElseThrow(() -> new RecursoNaoEncontradoException("Veiculo não encontrado: " + id));
    }

    public Veiculo salvar(Veiculo entidade) {
        return repository.save(entidade);
    }

    public void excluir(Long id) {
        repository.delete(buscar(id));
    }
}