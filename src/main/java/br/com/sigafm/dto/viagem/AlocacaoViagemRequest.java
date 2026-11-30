package br.com.sigafm.dto.viagem;

import jakarta.validation.constraints.NotNull;

public record AlocacaoViagemRequest(@NotNull Long veiculoId, @NotNull Long motoristaId) {
}
