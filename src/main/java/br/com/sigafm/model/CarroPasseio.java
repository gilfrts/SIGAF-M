package br.com.sigafm.model;

import jakarta.persistence.*;

import java.math.BigDecimal;

@Entity
@Table(name = "carros_passeio")
public class CarroPasseio extends Veiculo {
    @Column(nullable = false)
    private Integer capacidadePassageiros;
    @Column(nullable = false, precision = 8, scale = 2)
    private BigDecimal volumePortaMalas;

    protected CarroPasseio() {
    }

    public CarroPasseio(String placa, String modelo, String marca, Integer ano, BigDecimal km, Integer passageiros, BigDecimal portaMalas) {
        super(placa, modelo, marca, ano, km);
        this.capacidadePassageiros = passageiros;
        this.volumePortaMalas = portaMalas;
    }

    public void atualizarDados(String placa, String modelo, String marca, Integer ano,
                               Integer passageiros, BigDecimal portaMalas) {
        if (passageiros == null || passageiros <= 0 || portaMalas == null || portaMalas.signum() < 0) {
            throw new IllegalArgumentException("Capacidade de passageiros e volume do porta-malas inválidos.");
        }
        atualizarDadosComuns(placa, modelo, marca, ano);
        this.capacidadePassageiros = passageiros;
        this.volumePortaMalas = portaMalas;
    }

    public BigDecimal calcularCustoManutencaoPreventiva() {
        return new BigDecimal("450.00").add(volumePortaMalas.multiply(new BigDecimal("0.20")));
    }

    public boolean validarCompatibilidadeCNH(String categoria) {
        String c = categoria == null ? "" : categoria.toUpperCase().replaceAll("\\s+", "");
        return possuiCategoria(c, "B") || possuiCategoria(c, "C") || possuiCategoria(c, "D") || possuiCategoria(c, "E");
    }

    private boolean possuiCategoria(String categoria, String exigida) {
        return categoria.contains(exigida);
    }

    public Integer getCapacidadePassageiros() {
        return capacidadePassageiros;
    }

    public BigDecimal getVolumePortaMalas() {
        return volumePortaMalas;
    }
}
