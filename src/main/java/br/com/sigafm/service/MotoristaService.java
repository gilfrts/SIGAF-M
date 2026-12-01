package br.com.sigafm.service;

import br.com.sigafm.dto.motorista.MotoristaRequest;
import br.com.sigafm.exception.RecursoNaoEncontradoException;
import br.com.sigafm.model.Motorista;
import br.com.sigafm.repository.MotoristaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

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
        return repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Motorista não encontrado: " + id));
    }

    public Motorista criar(MotoristaRequest request) {
        String cpf = request.cpf().trim();
        String numeroCNH = request.numeroCNH().trim();
        validarUnicidade(cpf, numeroCNH, null);
        return repository.save(new Motorista(cpf, request.nome().trim(), numeroCNH,
                request.categoriaCNH().trim().toUpperCase(), request.dataValidadeCNH()));
    }

    public Motorista atualizar(Long id, MotoristaRequest request) {
        Motorista existente = repository.buscarParaAtualizacao(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Motorista não encontrado: " + id));
        String cpf = request.cpf().trim();
        String numeroCNH = request.numeroCNH().trim();
        validarUnicidade(cpf, numeroCNH, id);
        existente.atualizarDados(cpf, request.nome(), numeroCNH,
                request.categoriaCNH(), request.dataValidadeCNH());
        return repository.save(existente);
    }

    public void excluir(Long id) {
        repository.delete(buscar(id));
    }

    private void validarUnicidade(String cpf, String numeroCNH, Long idAtual) {
        repository.findByCpf(cpf).filter(m -> !m.getId().equals(idAtual)).ifPresent(m -> {
            throw new IllegalArgumentException("Já existe motorista cadastrado com este CPF.");
        });
        repository.findByNumeroCNH(numeroCNH).filter(m -> !m.getId().equals(idAtual)).ifPresent(m -> {
            throw new IllegalArgumentException("Já existe motorista cadastrado com este número de CNH.");
        });
    }
}
