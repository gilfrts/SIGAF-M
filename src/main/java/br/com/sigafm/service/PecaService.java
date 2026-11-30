package br.com.sigafm.service;

import br.com.sigafm.dto.os.CriarPecaRequest;
import br.com.sigafm.exception.RecursoNaoEncontradoException;
import br.com.sigafm.model.Peca;
import br.com.sigafm.repository.PecaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class PecaService {
    private final PecaRepository repository;

    public PecaService(PecaRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<Peca> listar() {
        return repository.findAll();
    }

    @Transactional(readOnly = true)
    public Peca buscar(Long id) {
        return obter(id);
    }

    public Peca criar(CriarPecaRequest request) {
        return repository.save(new Peca(request.codigo(), request.descricao(), request.valorUnitario(), request.quantidadeEstoque()));
    }

    public Peca registrarEntrada(Long id, Integer quantidade) {
        Peca p = repository.buscarParaAtualizacao(id).orElseThrow(() -> new RecursoNaoEncontradoException("Peça não encontrada: " + id));
        p.aumentarEstoque(quantidade);
        return repository.save(p);
    }

    private Peca obter(Long id) {
        return repository.findById(id).orElseThrow(() -> new RecursoNaoEncontradoException("Peça não encontrada: " + id));
    }
}
