package br.com.sigafm.model;

import br.com.sigafm.exception.QuilometragemInvalidaException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class RegistroViagemTest {
    @Test
    void calculaDistanciaComBaseNosHodometrosDeSaidaERetorno() {
        Secretaria secretaria = new Secretaria("Saúde", "SMS", "001");
        SolicitacaoViagem solicitacao = new SolicitacaoViagem(LocalDateTime.now(), LocalDateTime.now().plusHours(2), "Natal", "Atendimento", 2, secretaria);
        RegistroViagem registro = new RegistroViagem(solicitacao, new BigDecimal("1200"), LocalDateTime.now());
        registro.finalizarViagem(new BigDecimal("1275"), "Sem ocorrências");
        assertEquals(new BigDecimal("75"), registro.calcularDistanciaPercorrida());
    }

    @Test
    void naoPermiteQuilometragemDeRetornoMenorQueSaida() {
        Secretaria secretaria = new Secretaria("Saúde", "SMS", "001");
        SolicitacaoViagem solicitacao = new SolicitacaoViagem(LocalDateTime.now(), LocalDateTime.now().plusHours(2), "Natal", "Atendimento", 2, secretaria);
        RegistroViagem registro = new RegistroViagem(solicitacao, new BigDecimal("1200"), LocalDateTime.now());
        assertThrows(QuilometragemInvalidaException.class, () -> registro.finalizarViagem(new BigDecimal("1199"), null));
    }
}
