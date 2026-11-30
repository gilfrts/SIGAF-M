package br.com.sigafm.dto.os;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record CriarPecaRequest(@NotBlank String codigo,
                               @NotBlank String descricao,
                               @NotNull @DecimalMin("0.0") BigDecimal valorUnitario,
                               @NotNull @PositiveOrZero Integer quantidadeEstoque) {
}
