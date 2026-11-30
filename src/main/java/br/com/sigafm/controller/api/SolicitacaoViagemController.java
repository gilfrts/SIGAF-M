package br.com.sigafm.controller.api;

import br.com.sigafm.dto.viagem.AlocacaoViagemRequest;
import br.com.sigafm.dto.viagem.CriarSolicitacaoViagemRequest;
import br.com.sigafm.dto.viagem.FinalizacaoViagemRequest;
import br.com.sigafm.model.RegistroViagem;
import br.com.sigafm.model.SolicitacaoViagem;
import br.com.sigafm.service.SolicitacaoViagemService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/solicitacoes")
public class SolicitacaoViagemController {
    private final SolicitacaoViagemService service;

    public SolicitacaoViagemController(SolicitacaoViagemService service) {
        this.service = service;
    }

    @GetMapping
    public List<SolicitacaoViagem> listar() {
        return service.listar();
    }

    @GetMapping("/{id}")
    public SolicitacaoViagem buscar(@PathVariable Long id) {
        return service.buscar(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SolicitacaoViagem criar(@Valid @RequestBody CriarSolicitacaoViagemRequest request) {
        return service.criar(request.secretariaId(), request.dataHoraPrevistaSaida(), request.dataHoraPrevistaRetorno(), request.destino(), request.finalidade(), request.quantidadePassageiros());
    }

    @PostMapping("/{id}/aprovar")
    @PreAuthorize("hasRole('ADMIN')")
    public SolicitacaoViagem aprovar(@PathVariable Long id) {
        return service.aprovar(id);
    }

    @PostMapping("/{id}/rejeitar")
    @PreAuthorize("hasRole('ADMIN')")
    public SolicitacaoViagem rejeitar(@PathVariable Long id) {
        return service.rejeitar(id);
    }

    @PostMapping("/{id}/cancelar")
    public SolicitacaoViagem cancelar(@PathVariable Long id) {
        return service.cancelar(id);
    }

    @PostMapping("/{id}/alocar")
    public SolicitacaoViagem alocar(@PathVariable Long id, @Valid @RequestBody AlocacaoViagemRequest request) {
        return service.alocar(id, request.veiculoId(), request.motoristaId());
    }

    @PostMapping("/{id}/iniciar")
    @ResponseStatus(HttpStatus.CREATED)
    public RegistroViagem iniciar(@PathVariable Long id) {
        return service.iniciar(id);
    }

    @PostMapping("/{id}/finalizar")
    public SolicitacaoViagem finalizar(@PathVariable Long id, @Valid @RequestBody FinalizacaoViagemRequest request) {
        return service.finalizar(id, request.quilometragemRetorno(), request.observacoesDanos());
    }
}
