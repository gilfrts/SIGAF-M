package br.com.sigafm.exception;

public class ConflitoAgendamentoException extends RuntimeException {
    public ConflitoAgendamentoException(String mensagem) {
        super(mensagem);
    }
}