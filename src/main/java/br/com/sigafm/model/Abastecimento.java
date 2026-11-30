package br.com.sigafm.model;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;

import br.com.sigafm.model.interfaces.CalculavelCusto;

@Entity
@Table(name = "abastecimentos")
public class Abastecimento implements CalculavelCusto {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(optional = false)
    private Veiculo veiculo;
    @ManyToOne(optional = false)
    private Motorista motorista;
    @Column(nullable = false)
    private String posto;
    @Column(nullable = false)
    private LocalDateTime dataHora;
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal litros;
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal valorTotal;
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal quilometragem;

    protected Abastecimento() {
    }

    public Abastecimento(Veiculo v, Motorista m, String posto, LocalDateTime data, BigDecimal litros, BigDecimal valor, BigDecimal km) {
        if (litros == null || litros.signum() <= 0 || valor == null || valor.signum() <= 0)
            throw new IllegalArgumentException("Litros e valor devem ser positivos.");
        veiculo = v;
        motorista = m;
        this.posto = posto;
        dataHora = data;
        this.litros = litros;
        valorTotal = valor;
        quilometragem = km;
    }

    public BigDecimal calcularPrecoPorLitro() {
        return valorTotal.divide(litros, 2, RoundingMode.HALF_UP);
    }

    public BigDecimal calcularConsumoMedio(BigDecimal kmAnterior) {
        if (kmAnterior == null || quilometragem.compareTo(kmAnterior) <= 0)
            throw new IllegalArgumentException("Quilometragem anterior insuficiente.");
        return quilometragem.subtract(kmAnterior).divide(litros, 2, RoundingMode.HALF_UP);
    }

    public BigDecimal calcularCustoTotal() {
        return valorTotal;
    }

    public Long getId() {
        return id;
    }

    public Veiculo getVeiculo() {
        return veiculo;
    }

    public Motorista getMotorista() {
        return motorista;
    }

    public String getPosto() {
        return posto;
    }

    public String getNomePosto() {
        return posto;
    }

    public LocalDateTime getDataHora() {
        return dataHora;
    }

    public BigDecimal getLitros() {
        return litros;
    }

    public BigDecimal getQuantidadeLitros() {
        return litros;
    }

    public BigDecimal getValorTotal() {
        return valorTotal;
    }

    public BigDecimal getQuilometragem() {
        return quilometragem;
    }
}
