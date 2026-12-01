package br.com.sigafm.service;

import br.com.sigafm.dto.veiculo.VeiculoRequest;
import br.com.sigafm.exception.RecursoNaoEncontradoException;
import br.com.sigafm.model.Ambulancia;
import br.com.sigafm.model.Caminhao;
import br.com.sigafm.model.CarroPasseio;
import br.com.sigafm.model.Veiculo;
import br.com.sigafm.repository.VeiculoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.text.Normalizer;
import java.util.List;
import java.util.Locale;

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
        return repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Veículo não encontrado: " + id));
    }

    public Veiculo criar(VeiculoRequest request) {
        String placa = normalizarPlaca(request.placa());
        if (repository.findByPlaca(placa).isPresent()) {
            throw new IllegalArgumentException("Já existe veículo cadastrado com a placa " + placa + ".");
        }

        Veiculo novo = construirVeiculo(request, placa);
        return repository.save(novo);
    }

    public Veiculo atualizar(Long id, VeiculoRequest request) {
        Veiculo existente = repository.buscarParaAtualizacao(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Veículo não encontrado: " + id));
        String placa = normalizarPlaca(request.placa());

        repository.findByPlaca(placa)
                .filter(outro -> !outro.getId().equals(id))
                .ifPresent(outro -> {
                    throw new IllegalArgumentException("Já existe outro veículo cadastrado com a placa " + placa + ".");
                });

        String tipoInformado = normalizarTipo(request.tipo());
        if (!tipoDoVeiculo(existente).equals(tipoInformado)) {
            throw new IllegalArgumentException("Não é permitido alterar o tipo de um veículo já cadastrado.");
        }

        if (existente instanceof CarroPasseio carro) {
            carro.atualizarDados(placa, request.modelo(), request.marca(), request.anoFabricacao(),
                    exigir(request.capacidadePassageiros(), "capacidadePassageiros"),
                    exigir(request.volumePortaMalas(), "volumePortaMalas"));
        } else if (existente instanceof Ambulancia ambulancia) {
            ambulancia.atualizarDados(placa, request.modelo(), request.marca(), request.anoFabricacao(),
                    exigir(request.possuiUTIMovel(), "possuiUTIMovel"),
                    exigirTexto(request.registroSanitario(), "registroSanitario"));
        } else if (existente instanceof Caminhao caminhao) {
            caminhao.atualizarDados(placa, request.modelo(), request.marca(), request.anoFabricacao(),
                    exigir(request.capacidadeCargaToneladas(), "capacidadeCargaToneladas"),
                    exigir(request.quantidadeEixos(), "quantidadeEixos"));
        }

        // A quilometragem só pode permanecer igual ou aumentar; flags operacionais nunca vêm do JSON.
        existente.atualizarQuilometragem(request.quilometragemAtual());
        return repository.save(existente);
    }

    public void excluir(Long id) {
        repository.delete(buscar(id));
    }

    private Veiculo construirVeiculo(VeiculoRequest request, String placa) {
        String tipo = normalizarTipo(request.tipo());
        validarDadosComuns(request);
        BigDecimal km = request.quilometragemAtual();

        return switch (tipo) {
            case "CARRO_PASSEIO" -> new CarroPasseio(placa, request.modelo().trim(), request.marca().trim(),
                    request.anoFabricacao(), km,
                    exigir(request.capacidadePassageiros(), "capacidadePassageiros"),
                    exigir(request.volumePortaMalas(), "volumePortaMalas"));
            case "AMBULANCIA" -> new Ambulancia(placa, request.modelo().trim(), request.marca().trim(),
                    request.anoFabricacao(), km,
                    exigir(request.possuiUTIMovel(), "possuiUTIMovel"),
                    exigirTexto(request.registroSanitario(), "registroSanitario"));
            case "CAMINHAO" -> new Caminhao(placa, request.modelo().trim(), request.marca().trim(),
                    request.anoFabricacao(), km,
                    exigir(request.capacidadeCargaToneladas(), "capacidadeCargaToneladas"),
                    exigir(request.quantidadeEixos(), "quantidadeEixos"));
            default -> throw new IllegalArgumentException("Tipo de veículo inválido: " + request.tipo());
        };
    }

    private void validarDadosComuns(VeiculoRequest request) {
        if (request.modelo() == null || request.modelo().isBlank()
                || request.marca() == null || request.marca().isBlank()) {
            throw new IllegalArgumentException("Modelo e marca são obrigatórios.");
        }
        if (request.anoFabricacao() == null || request.anoFabricacao() < 1900 || request.anoFabricacao() > 2100) {
            throw new IllegalArgumentException("Ano de fabricação inválido.");
        }
        if (request.quilometragemAtual() == null || request.quilometragemAtual().signum() < 0) {
            throw new IllegalArgumentException("A quilometragem deve ser zero ou positiva.");
        }
    }

    private String tipoDoVeiculo(Veiculo veiculo) {
        if (veiculo instanceof CarroPasseio) return "CARRO_PASSEIO";
        if (veiculo instanceof Ambulancia) return "AMBULANCIA";
        if (veiculo instanceof Caminhao) return "CAMINHAO";
        throw new IllegalStateException("Subtipo de veículo não reconhecido.");
    }

    private String normalizarTipo(String tipo) {
        if (tipo == null) return "";
        String semAcentos = Normalizer.normalize(tipo.trim().toUpperCase(Locale.ROOT), Normalizer.Form.NFD)
                .replaceAll("\\p{M}+", "");
        String normalizado = semAcentos.replaceAll("\\s+", "_");
        if (normalizado.equals("CARRO_DE_PASSEIO")) return "CARRO_PASSEIO";
        return normalizado;
    }

    private String normalizarPlaca(String placa) {
        if (placa == null || placa.isBlank()) throw new IllegalArgumentException("Placa obrigatória.");
        String normalizada = placa.trim().toUpperCase(Locale.ROOT);
        if (normalizada.length() > 10) throw new IllegalArgumentException("Placa deve ter no máximo 10 caracteres.");
        return normalizada;
    }

    private <T> T exigir(T valor, String campo) {
        if (valor == null) throw new IllegalArgumentException("Campo obrigatório para o tipo selecionado: " + campo);
        if (valor instanceof Integer numero && numero <= 0)
            throw new IllegalArgumentException(campo + " deve ser positivo.");
        if (valor instanceof BigDecimal decimal && decimal.signum() < 0)
            throw new IllegalArgumentException(campo + " não pode ser negativo.");
        if (valor instanceof BigDecimal decimal && campo.equals("capacidadeCargaToneladas") && decimal.signum() == 0)
            throw new IllegalArgumentException(campo + " deve ser positivo.");
        return valor;
    }

    private String exigirTexto(String valor, String campo) {
        if (valor == null || valor.isBlank()) throw new IllegalArgumentException("Campo obrigatório para o tipo selecionado: " + campo);
        return valor.trim();
    }
}
