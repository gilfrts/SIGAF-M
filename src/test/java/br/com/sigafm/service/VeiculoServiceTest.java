package br.com.sigafm.service;

import br.com.sigafm.dto.veiculo.VeiculoRequest;
import br.com.sigafm.exception.QuilometragemInvalidaException;
import br.com.sigafm.model.CarroPasseio;
import br.com.sigafm.model.Veiculo;
import br.com.sigafm.repository.VeiculoRepository;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class VeiculoServiceTest {
    @Test
    void atualizacaoPreservaDisponibilidadeEEstadoDeManutencao() {
        VeiculoRepository repository = mock(VeiculoRepository.class);
        CarroPasseio existente = new CarroPasseio("ABC1D23", "Sedan", "Marca", 2022,
                new BigDecimal("1000"), 5, new BigDecimal("400"));
        existente.marcarEmManutencao();
        setId(existente, 1L);
        when(repository.buscarParaAtualizacao(1L)).thenReturn(Optional.of(existente));
        when(repository.findByPlaca("ABC1D24")).thenReturn(Optional.empty());
        when(repository.save(any(Veiculo.class))).thenAnswer(invocation -> invocation.getArgument(0));
        VeiculoService service = new VeiculoService(repository);

        VeiculoRequest request = new VeiculoRequest("CARRO_PASSEIO", "ABC1D24", "Sedan atualizado", "Marca",
                2023, new BigDecimal("1000"), 5, new BigDecimal("420"), null, null, null, null);
        service.atualizar(1L, request);

        assertFalse(existente.isDisponivel());
        assertTrue(existente.isEmManutencao());
        assertEquals("ABC1D24", existente.getPlaca());
    }

    @Test
    void atualizacaoNaoPermiteReduzirQuilometragem() {
        VeiculoRepository repository = mock(VeiculoRepository.class);
        CarroPasseio existente = new CarroPasseio("ABC1D23", "Sedan", "Marca", 2022,
                new BigDecimal("1000"), 5, new BigDecimal("400"));
        setId(existente, 1L);
        when(repository.buscarParaAtualizacao(1L)).thenReturn(Optional.of(existente));
        when(repository.findByPlaca("ABC1D23")).thenReturn(Optional.of(existente));
        VeiculoService service = new VeiculoService(repository);

        VeiculoRequest request = new VeiculoRequest("CARRO_PASSEIO", "ABC1D23", "Sedan", "Marca",
                2022, new BigDecimal("999"), 5, new BigDecimal("400"), null, null, null, null);

        assertThrows(QuilometragemInvalidaException.class, () -> service.atualizar(1L, request));
        verify(repository, never()).save(any());
    }

    private void setId(Object entity, long id) {
        try {
            var field = entity.getClass().getSuperclass().getDeclaredField("id");
            field.setAccessible(true);
            field.set(entity, id);
        } catch (ReflectiveOperationException exception) {
            throw new AssertionError(exception);
        }
    }
}
