package br.com.sigafm.dto.viagem;

import jakarta.validation.constraints.*;

import java.time.LocalDateTime;

public record CriarSolicitacaoViagemRequest(
        @NotNull Long secretariaId,
        @NotNull LocalDateTime dataHoraPrevistaSaida,
        @NotNull LocalDateTime dataHoraPrevistaRetorno,
        @NotBlank String destino,
        @NotBlank String finalidade,
        @NotNull @Positive Integer quantidadePassageiros) {
}
