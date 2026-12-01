package br.com.sigafm.model;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class PolimorfismoVeiculoTest {
    @Test
    void subclassesCalculamManutencaoDeFormaDiferente() {
        Veiculo carro = new CarroPasseio("ABC1D23", "Sedan", "Marca", 2022, BigDecimal.ZERO, 5, new BigDecimal("400"));
        Veiculo caminhao = new Caminhao("DEF4G56", "Truck", "Marca", 2020, BigDecimal.ZERO, new BigDecimal("10"), 3);
        assertNotEquals(carro.calcularCustoManutencaoPreventiva(), caminhao.calcularCustoManutencaoPreventiva());
    }

    @Test
    void carroAceitaCategoriaB() {
        Veiculo carro = new CarroPasseio("ABC1D23", "Sedan", "Marca", 2022, BigDecimal.ZERO, 5, new BigDecimal("400"));
        assertTrue(carro.validarCompatibilidadeCNH("B"));
    }
    @Test
    void reconheceCategoriasCombinadasDaCnh() {
        Veiculo carro = new CarroPasseio("ABC1D23", "Sedan", "Marca", 2022, BigDecimal.ZERO, 5, new BigDecimal("400"));
        Veiculo caminhao = new Caminhao("DEF4G56", "Truck", "Marca", 2020, BigDecimal.ZERO, new BigDecimal("10"), 3);

        assertTrue(carro.validarCompatibilidadeCNH("AB"));
        assertTrue(caminhao.validarCompatibilidadeCNH("AC"));
    }

}
