package br.com.sigafm.controller.api;

import br.com.sigafm.dto.os.CriarPecaRequest;
import br.com.sigafm.dto.os.EntradaEstoqueRequest;
import br.com.sigafm.model.Peca;
import br.com.sigafm.service.PecaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/pecas")
public class PecaController {
    private final PecaService service;

    public PecaController(PecaService service) {
        this.service = service;
    }

    @GetMapping
    public List<Peca> listar() {
        return service.listar();
    }

    @GetMapping("/{id}")
    public Peca buscar(@PathVariable Long id) {
        return service.buscar(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    public Peca criar(@Valid @RequestBody CriarPecaRequest request) {
        return service.criar(request);
    }

    @PostMapping("/{id}/entrada-estoque")
    @PreAuthorize("hasRole('ADMIN')")
    public Peca entradaEstoque(@PathVariable Long id, @Valid @RequestBody EntradaEstoqueRequest request) {
        return service.registrarEntrada(id, request.quantidade());
    }
}
