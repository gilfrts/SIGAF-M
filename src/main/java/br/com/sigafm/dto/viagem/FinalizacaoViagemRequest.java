package br.com.sigafm.dto.viagem;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.DecimalMin;

import java.math.BigDecimal;

public record FinalizacaoViagemRequest(@NotNull @DecimalMin("0.0") BigDecimal quilometragemRetorno,
                                       String observacoesDanos) {
}
