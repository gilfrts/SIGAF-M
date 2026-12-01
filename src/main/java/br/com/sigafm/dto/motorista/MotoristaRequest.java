package br.com.sigafm.dto.motorista;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import java.time.LocalDate;

public record MotoristaRequest(
        @NotBlank String cpf,
        @NotBlank String nome,
        @NotBlank String numeroCNH,
        @NotBlank @Pattern(regexp = "(?i)[A-E]{1,2}", message = "Informe uma categoria de CNH válida.") String categoriaCNH,
        @NotNull LocalDate dataValidadeCNH
) {
}
