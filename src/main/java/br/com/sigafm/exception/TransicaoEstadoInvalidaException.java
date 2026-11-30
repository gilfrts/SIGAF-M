package br.com.sigafm.exception;

public class TransicaoEstadoInvalidaException extends RuntimeException {
    public TransicaoEstadoInvalidaException(String mensagem) {
        super(mensagem);
    }
}