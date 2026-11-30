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

    public BigDecimal calcularCustoManutencaoPreventiva() {
        return new BigDecimal("450.00").add(volumePortaMalas.multiply(new BigDecimal("0.20")));
    }

    public boolean validarCompatibilidadeCNH(String c) {
        return "B".equalsIgnoreCase(c) || "C".equalsIgnoreCase(c) || "D".equalsIgnoreCase(c) || "E".equalsIgnoreCase(c);
    }

    public Integer getCapacidadePassageiros() {
        return capacidadePassageiros;
    }

    public BigDecimal getVolumePortaMalas() {
        return volumePortaMalas;
    }
}
