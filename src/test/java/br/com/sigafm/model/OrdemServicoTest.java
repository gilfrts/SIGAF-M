package br.com.sigafm.model;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class OrdemServicoTest {
    @Test
    void naoPermiteConcluirAntesDaExecucao() {
        Veiculo v = new CarroPasseio("ABC1D23", "Sedan", "Marca", 2022, BigDecimal.ZERO, 5, new BigDecimal("400"));
        OrdemServico os = new OrdemServico(v, "Mecânico", "Falha", BigDecimal.ZERO);
        assertThrows(RuntimeException.class, os::concluir);
    }

    @Test
    void estoqueInsuficienteImpedeAdicionarPeca() {
        Veiculo v = new CarroPasseio("XYZ1A23", "Sedan", "Marca", 2022, BigDecimal.ZERO, 5, new BigDecimal("400"));
        OrdemServico os = new OrdemServico(v, "Mecânico", "Falha", BigDecimal.ZERO);
        os.iniciarDiagnostico();
        Peca p = new Peca("P-01", "Filtro", new BigDecimal("20"), 1);
        assertThrows(RuntimeException.class, () -> os.adicionarPeca(p, 2));
        assertEquals(1, p.getQuantidadeEstoque());
    }

    @Test
    void aberturaIndisponibilizaVeiculo() {
        Veiculo v = new CarroPasseio("ABC1D23", "Sedan", "Marca", 2022, BigDecimal.ZERO, 5, new BigDecimal("400"));
        new OrdemServico(v, "Mecânico", "Falha", BigDecimal.ZERO);
        assertFalse(v.isDisponivel());
    }
}
