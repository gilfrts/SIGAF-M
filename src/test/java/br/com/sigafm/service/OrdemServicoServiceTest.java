package br.com.sigafm.service;

import br.com.sigafm.model.*;
import br.com.sigafm.exception.ConflitoAgendamentoException;
import br.com.sigafm.repository.*;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;

class OrdemServicoServiceTest {
    @Test
    void adicionarPecaAtualizaEstoqueEPreservaPrecoHistorico() {
        OrdemServicoRepository ordens = mock(OrdemServicoRepository.class);
        VeiculoRepository veiculos = mock(VeiculoRepository.class);
        PecaRepository pecas = mock(PecaRepository.class);
        br.com.sigafm.repository.SolicitacaoViagemRepository solicitacoes = mock(br.com.sigafm.repository.SolicitacaoViagemRepository.class);
        Veiculo veiculo = new CarroPasseio("ABC1D23", "Sedan", "Marca", 2022, BigDecimal.ZERO, 5, new BigDecimal("400"));
        OrdemServico os = new OrdemServico(veiculo, "Mecânico", "Revisão", BigDecimal.ZERO);
        os.iniciarDiagnostico();
        Peca peca = new Peca("P-01", "Filtro", new BigDecimal("25.50"), 5);
        when(ordens.findById(1L)).thenReturn(Optional.of(os));
        when(ordens.buscarParaAtualizacao(1L)).thenReturn(Optional.of(os));
        when(pecas.buscarParaAtualizacao(2L)).thenReturn(Optional.of(peca));
        when(ordens.save(any())).thenAnswer(inv -> inv.getArgument(0));
        OrdemServicoService service = new OrdemServicoService(ordens, veiculos, pecas, solicitacoes);

        OrdemServico atualizada = service.adicionarPeca(1L, 2L, 2);

        assertEquals(3, peca.getQuantidadeEstoque());
        assertEquals(new BigDecimal("51.00"), atualizada.calcularCustoTotal());
        verify(pecas).save(peca);
    }
    @Test
    void permiteMaisDeUmaOrdemAbertaParaOMesmoVeiculo() {
        OrdemServicoRepository ordens = mock(OrdemServicoRepository.class);
        VeiculoRepository veiculos = mock(VeiculoRepository.class);
        PecaRepository pecas = mock(PecaRepository.class);
        br.com.sigafm.repository.SolicitacaoViagemRepository solicitacoes = mock(br.com.sigafm.repository.SolicitacaoViagemRepository.class);
        Veiculo veiculo = new CarroPasseio("ABC1D23", "Sedan", "Marca", 2022, BigDecimal.ZERO, 5, new BigDecimal("400"));
        veiculo.marcarEmManutencao(); // representa que uma OS anterior ainda está aberta
        when(veiculos.buscarParaAtualizacao(10L)).thenReturn(Optional.of(veiculo));
        when(solicitacoes.existsByVeiculoIdAndStatusIn(eq(10L), anyCollection())).thenReturn(false);
        when(ordens.save(any())).thenAnswer(inv -> inv.getArgument(0));
        OrdemServicoService service = new OrdemServicoService(ordens, veiculos, pecas, solicitacoes);

        OrdemServico nova = service.abrir(10L, "Mecânico", "Segunda manutenção", BigDecimal.ZERO);

        assertNotNull(nova);
        assertTrue(veiculo.isEmManutencao());
        verify(ordens).save(any(OrdemServico.class));
    }

    @Test
    void impedeAbrirOrdemQuandoVeiculoEstaEmViagem() {
        OrdemServicoRepository ordens = mock(OrdemServicoRepository.class);
        VeiculoRepository veiculos = mock(VeiculoRepository.class);
        PecaRepository pecas = mock(PecaRepository.class);
        br.com.sigafm.repository.SolicitacaoViagemRepository solicitacoes = mock(br.com.sigafm.repository.SolicitacaoViagemRepository.class);
        Veiculo veiculo = new CarroPasseio("ABC1D23", "Sedan", "Marca", 2022, BigDecimal.ZERO, 5, new BigDecimal("400"));
        when(veiculos.buscarParaAtualizacao(10L)).thenReturn(Optional.of(veiculo));
        when(solicitacoes.existsByVeiculoIdAndStatusIn(eq(10L), anyCollection())).thenReturn(true);
        OrdemServicoService service = new OrdemServicoService(ordens, veiculos, pecas, solicitacoes);

        assertThrows(ConflitoAgendamentoException.class,
                () -> service.abrir(10L, "Mecânico", "Revisão", BigDecimal.ZERO));
        verify(ordens, never()).save(any());
    }

}
