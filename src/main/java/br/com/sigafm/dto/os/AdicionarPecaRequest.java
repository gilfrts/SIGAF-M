package br.com.sigafm.dto.os;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record AdicionarPecaRequest(@NotNull Long pecaId, @NotNull @Positive Integer quantidade) {
}
