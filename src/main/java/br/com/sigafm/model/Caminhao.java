package br.com.sigafm.model;

import jakarta.persistence.*;

import java.math.BigDecimal;

@Entity
@Table(name = "caminhoes")
public class Caminhao extends Veiculo {
    @Column(nullable = false, precision = 8, scale = 2)
    private BigDecimal capacidadeCargaToneladas;
    @Column(nullable = false)
    private Integer quantidadeEixos;

    protected Caminhao() {
    }

    public Caminhao(String placa, String modelo, String marca, Integer ano, BigDecimal km, BigDecimal carga, Integer eixos) {
        super(placa, modelo, marca, ano, km);
        this.capacidadeCargaToneladas = carga;
        this.quantidadeEixos = eixos;
    }

    public BigDecimal calcularCustoManutencaoPreventiva() {
        return new BigDecimal("850.00").add(capacidadeCargaToneladas.multiply(new BigDecimal("35.00"))).add(BigDecimal.valueOf(quantidadeEixos * 40L));
    }

    public boolean validarCompatibilidadeCNH(String c) {
        return "C".equalsIgnoreCase(c) || "D".equalsIgnoreCase(c) || "E".equalsIgnoreCase(c);
    }

    public BigDecimal getCapacidadeCargaToneladas() {
        return capacidadeCargaToneladas;
    }

    public Integer getQuantidadeEixos() {
        return quantidadeEixos;
    }
}
