package br.com.sigafm.dto.abastecimento;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record CriarAbastecimentoRequest(@NotNull Long veiculoId,
                                        @NotNull Long motoristaId,
                                        @NotBlank String nomePosto,
                                        @NotNull LocalDateTime dataHora,
                                        @NotNull @DecimalMin("0.01") BigDecimal quantidadeLitros,
                                        @NotNull @DecimalMin("0.01") BigDecimal valorTotal,
                                        @NotNull @DecimalMin("0.0") BigDecimal quilometragem) {
}
