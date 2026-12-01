package br.com.sigafm.dto.secretaria;

import jakarta.validation.constraints.NotBlank;

public record SecretariaRequest(
        @NotBlank String nome,
        @NotBlank String sigla,
        @NotBlank String centroCusto
) {
}
