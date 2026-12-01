package br.com.sigafm.controller.api;

import br.com.sigafm.dto.abastecimento.CriarAbastecimentoRequest;
import br.com.sigafm.model.Abastecimento;
import br.com.sigafm.service.AbastecimentoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/abastecimentos")
public class AbastecimentoController {
    private final AbastecimentoService service;

    public AbastecimentoController(AbastecimentoService service) {
        this.service = service;
    }

    @GetMapping
    public List<Abastecimento> listar() {
        return service.listar();
    }

    @GetMapping("/{id}")
    public Abastecimento buscar(@PathVariable Long id) {
        return service.buscar(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Abastecimento registrar(@Valid @RequestBody CriarAbastecimentoRequest request) {
        return service.registrar(request.veiculoId(), request.motoristaId(), request.nomePosto(), request.dataHora(), request.quantidadeLitros(), request.valorTotal(), request.quilometragem());
    }

    @GetMapping("/{id}/consumo-medio")
    public Map<String, BigDecimal> consumoMedio(@PathVariable Long id) {
        return Map.of("kmPorLitro", service.calcularConsumoMedio(id));
    }

    @GetMapping("/{id}/preco-por-litro")
    public Map<String, BigDecimal> precoPorLitro(@PathVariable Long id) {
        return Map.of("precoPorLitro", service.buscar(id).calcularPrecoPorLitro());
    }
}
