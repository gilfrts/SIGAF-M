package br.com.sigafm.model;

import jakarta.persistence.*;

import java.math.BigDecimal;

@Entity
@Table(name = "ambulancias")
public class Ambulancia extends Veiculo {
    @Column(nullable = false)
    private boolean possuiUTIMovel;
    @Column(nullable = false)
    private String registroSanitario;

    protected Ambulancia() {
    }

    public Ambulancia(String placa, String modelo, String marca, Integer ano, BigDecimal km, boolean uti, String registro) {
        super(placa, modelo, marca, ano, km);
        this.possuiUTIMovel = uti;
        this.registroSanitario = registro;
    }

    public BigDecimal calcularCustoManutencaoPreventiva() {
        return possuiUTIMovel ? new BigDecimal("1250.00") : new BigDecimal("950.00");
    }

    public boolean validarCompatibilidadeCNH(String c) {
        return "D".equalsIgnoreCase(c) || "E".equalsIgnoreCase(c);
    }

    public boolean isPossuiUTIMovel() {
        return possuiUTIMovel;
    }

    public String getRegistroSanitario() {
        return registroSanitario;
    }
}
