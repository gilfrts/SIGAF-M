package br.com.sigafm.exception;

public class OrdemServicoIncompletaException extends RuntimeException {
    public OrdemServicoIncompletaException(String mensagem) {
        super(mensagem);
    }
}