package br.com.sigafm.service;

import br.com.sigafm.model.*;
import br.com.sigafm.repository.*;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AbastecimentoServiceTest {
    @Test
    void calculaConsumoUsandoAbastecimentoAnteriorDoMesmoVeiculo() {
        AbastecimentoRepository abastecimentos = mock(AbastecimentoRepository.class);
        VeiculoRepository veiculos = mock(VeiculoRepository.class);
        MotoristaRepository motoristas = mock(MotoristaRepository.class);
        Veiculo veiculo = new CarroPasseio("ABC1D23", "Sedan", "Marca", 2022, new BigDecimal("150"), 5, new BigDecimal("400"));
        Motorista motorista = new Motorista("00000000000", "Motorista", "12345678901", "B", LocalDate.now().plusYears(1));
        try {
            var f = veiculo.getClass().getSuperclass().getDeclaredField("id");
            f.setAccessible(true);
            f.set(veiculo, 5L);
        } catch (ReflectiveOperationException e) {
            throw new AssertionError(e);
        }
        LocalDateTime momento = LocalDateTime.now();
        Abastecimento atual = new Abastecimento(veiculo, motorista, "Posto", momento, new BigDecimal("20"), new BigDecimal("110"), new BigDecimal("150"));
        Abastecimento anterior = new Abastecimento(veiculo, motorista, "Posto", momento.minusDays(5), new BigDecimal("18"), new BigDecimal("95"), new BigDecimal("100"));
        when(abastecimentos.findById(1L)).thenReturn(Optional.of(atual));
        when(abastecimentos.findTopByVeiculoIdAndDataHoraBeforeOrderByDataHoraDesc(anyLong(), any())).thenReturn(Optional.of(anterior));
        AbastecimentoService service = new AbastecimentoService(abastecimentos, veiculos, motoristas);

        assertEquals(new BigDecimal("2.50"), service.calcularConsumoMedio(1L));
    }
}
