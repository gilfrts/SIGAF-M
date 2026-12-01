package br.com.sigafm.dto.veiculo;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

/** Dados editáveis de um veículo. Campos operacionais (disponibilidade e manutenção)
 * não são recebidos do cliente para preservar as regras de negócio.
 */
public record VeiculoRequest(
        @NotBlank String tipo,
        @NotBlank String placa,
        @NotBlank String modelo,
        @NotBlank String marca,
        @NotNull @Min(1900) @Max(2100) Integer anoFabricacao,
        @NotNull @DecimalMin("0.0") BigDecimal quilometragemAtual,
        Integer capacidadePassageiros,
        @DecimalMin("0.0") BigDecimal volumePortaMalas,
        Boolean possuiUTIMovel,
        String registroSanitario,
        @DecimalMin("0.01") BigDecimal capacidadeCargaToneladas,
        Integer quantidadeEixos
) {
}
