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

    public void atualizarDados(String placa, String modelo, String marca, Integer ano,
                               BigDecimal carga, Integer eixos) {
        if (carga == null || carga.signum() <= 0 || eixos == null || eixos <= 0) {
            throw new IllegalArgumentException("Capacidade de carga e quantidade de eixos devem ser positivos.");
        }
        atualizarDadosComuns(placa, modelo, marca, ano);
        this.capacidadeCargaToneladas = carga;
        this.quantidadeEixos = eixos;
    }

    public BigDecimal calcularCustoManutencaoPreventiva() {
        return new BigDecimal("850.00").add(capacidadeCargaToneladas.multiply(new BigDecimal("35.00"))).add(BigDecimal.valueOf(quantidadeEixos * 40L));
    }

    public boolean validarCompatibilidadeCNH(String categoria) {
        String c = categoria == null ? "" : categoria.toUpperCase().replaceAll("\\s+", "");
        return possuiCategoria(c, "C") || possuiCategoria(c, "D") || possuiCategoria(c, "E");
    }

    private boolean possuiCategoria(String categoria, String exigida) {
        return categoria.contains(exigida);
    }

    public BigDecimal getCapacidadeCargaToneladas() {
        return capacidadeCargaToneladas;
    }

    public Integer getQuantidadeEixos() {
        return quantidadeEixos;
    }
}
