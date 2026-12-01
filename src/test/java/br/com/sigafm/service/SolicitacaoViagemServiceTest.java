package br.com.sigafm.service;

import br.com.sigafm.exception.CNHIncompativelException;
import br.com.sigafm.exception.ConflitoAgendamentoException;
import br.com.sigafm.model.*;
import br.com.sigafm.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class SolicitacaoViagemServiceTest {
    private SolicitacaoViagemRepository solicitacoes;
    private VeiculoRepository veiculos;
    private MotoristaRepository motoristas;
    private OrdemServicoRepository ordens;
    private RegistroViagemRepository registros;
    private SecretariaRepository secretarias;
    private SolicitacaoViagemService service;
    private Veiculo veiculo;
    private Motorista motorista;
    private SolicitacaoViagem solicitacao;

    @BeforeEach
    void configurar() {
        solicitacoes = mock(SolicitacaoViagemRepository.class);
        veiculos = mock(VeiculoRepository.class);
        motoristas = mock(MotoristaRepository.class);
        ordens = mock(OrdemServicoRepository.class);
        registros = mock(RegistroViagemRepository.class);
        secretarias = mock(SecretariaRepository.class);
        service = new SolicitacaoViagemService(solicitacoes, veiculos, motoristas, ordens, registros, secretarias);
        veiculo = new CarroPasseio("ABC1D23", "Sedan", "Marca", 2022, BigDecimal.ZERO, 5, new BigDecimal("400"));
        motorista = new Motorista("00000000000", "Motorista", "12345678901", "B", LocalDate.now().plusYears(2));
        setId(veiculo, 10L);
        setId(motorista, 20L);
        Secretaria secretaria = new Secretaria("Secretaria de Saúde", "SMS", "001");
        solicitacao = new SolicitacaoViagem(LocalDateTime.now().plusDays(1), LocalDateTime.now().plusDays(1).plusHours(2), "Natal", "Serviço", 3, secretaria);
        solicitacao.aprovar();
        when(solicitacoes.findById(anyLong())).thenReturn(Optional.of(solicitacao));
        when(solicitacoes.buscarParaAtualizacao(anyLong())).thenReturn(Optional.of(solicitacao));
        when(veiculos.buscarParaAtualizacao(anyLong())).thenReturn(Optional.of(veiculo));
        when(motoristas.buscarParaAtualizacao(anyLong())).thenReturn(Optional.of(motorista));
        when(ordens.existsByVeiculoIdAndEstadoNotIn(anyLong(), anyCollection())).thenReturn(false);
        when(solicitacoes.existeConflitoVeiculo(anyLong(), anyLong(), anyCollection(), any(), any())).thenReturn(false);
        when(solicitacoes.existeConflitoMotorista(anyLong(), anyLong(), anyCollection(), any(), any())).thenReturn(false);
    }

    @Test
    void alocaVeiculoEMotoristaQuandoTodosOsCriteriosSaoAtendidos() {
        when(veiculos.buscarParaAtualizacao(10L)).thenReturn(Optional.of(veiculo));
        when(motoristas.buscarParaAtualizacao(20L)).thenReturn(Optional.of(motorista));
        // O identificador é atribuído pelo banco; aqui o mock de persistência simula uma solicitação existente.
        setId(solicitacao, 1L);
        // Disponibilidade física é validada no início da viagem. Uma reserva futura
        // pode ser feita se as consultas não encontrarem conflito de período.
        veiculo.marcarIndisponivel();
        motorista.ocupar();
        service.alocar(1L, 10L, 20L);
        assertSame(veiculo, solicitacao.getVeiculo());
        assertSame(motorista, solicitacao.getMotorista());
    }

    @Test
    void rejeitaCategoriaCnhIncompativel() {
        Motorista categoriaIncompativel = new Motorista("11111111111", "Motorista", "12345678902", "A", LocalDate.now().plusYears(1));
        when(motoristas.buscarParaAtualizacao(20L)).thenReturn(Optional.of(categoriaIncompativel));
        setId(solicitacao, 1L);
        assertThrows(CNHIncompativelException.class, () -> service.alocar(1L, 10L, 20L));
    }

    @Test
    void rejeitaConflitoDeAgenda() {
        setId(solicitacao, 1L);
        when(solicitacoes.existeConflitoVeiculo(anyLong(), anyLong(), anyCollection(), any(), any())).thenReturn(true);
        assertThrows(ConflitoAgendamentoException.class, () -> service.alocar(1L, 10L, 20L));
    }

    private void setId(Object entidade, long id) {
        try {
            Class<?> tipo = entidade.getClass();
            while (tipo != null) {
                try {
                    var f = tipo.getDeclaredField("id");
                    f.setAccessible(true);
                    f.set(entidade, id);
                    return;
                } catch (NoSuchFieldException ignored) {
                    tipo = tipo.getSuperclass();
                }
            }
            throw new NoSuchFieldException("id");
        } catch (ReflectiveOperationException e) {
            throw new AssertionError(e);
        }
    }
}
