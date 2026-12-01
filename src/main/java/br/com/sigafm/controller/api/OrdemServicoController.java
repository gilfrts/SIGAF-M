package br.com.sigafm.controller.api;

import br.com.sigafm.dto.os.AdicionarPecaRequest;
import br.com.sigafm.dto.os.CriarOrdemServicoRequest;
import br.com.sigafm.model.OrdemServico;
import br.com.sigafm.service.OrdemServicoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.math.BigDecimal;
import java.util.Map;

@RestController
@RequestMapping("/api/ordens-servico")
public class OrdemServicoController {
    private final OrdemServicoService service;

    public OrdemServicoController(OrdemServicoService service) {
        this.service = service;
    }

    @GetMapping
    public List<OrdemServico> listar() {
        return service.listar();
    }

    @GetMapping("/{id}")
    public OrdemServico buscar(@PathVariable Long id) {
        return service.buscar(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OrdemServico abrir(@Valid @RequestBody CriarOrdemServicoRequest request) {
        return service.abrir(request.veiculoId(), request.mecanicoResponsavel(), request.descricaoProblema(), request.valorMaoDeObra());
    }

    @PostMapping("/{id}/diagnostico")
    public OrdemServico diagnostico(@PathVariable Long id) {
        return service.iniciarDiagnostico(id);
    }

    @PostMapping("/{id}/aguardar-pecas")
    public OrdemServico aguardarPecas(@PathVariable Long id) {
        return service.aguardarPecas(id);
    }

    @PostMapping("/{id}/execucao")
    public OrdemServico iniciarExecucao(@PathVariable Long id) {
        return service.iniciarExecucao(id);
    }

    @PostMapping("/{id}/pecas")
    public OrdemServico adicionarPeca(@PathVariable Long id, @Valid @RequestBody AdicionarPecaRequest request) {
        return service.adicionarPeca(id, request.pecaId(), request.quantidade());
    }

    @GetMapping("/{id}/custo-total")
    public Map<String, BigDecimal> custoTotal(@PathVariable Long id) {
        return Map.of("custoTotal", service.buscar(id).calcularCustoTotal());
    }

    @PostMapping("/{id}/concluir")
    public OrdemServico concluir(@PathVariable Long id) {
        return service.concluir(id);
    }

    @PostMapping("/{id}/cancelar")
    public OrdemServico cancelar(@PathVariable Long id) {
        return service.cancelar(id);
    }
}
