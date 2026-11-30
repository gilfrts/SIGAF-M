package br.com.sigafm.dto.os;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.DecimalMin;

import java.math.BigDecimal;

public record CriarOrdemServicoRequest(@NotNull Long veiculoId,
                                       @NotBlank String mecanicoResponsavel,
                                       @NotBlank String descricaoProblema,
                                       @NotNull @DecimalMin("0.0") BigDecimal valorMaoDeObra) {
}
