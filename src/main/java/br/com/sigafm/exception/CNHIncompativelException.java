package br.com.sigafm.exception;

public class CNHIncompativelException extends RuntimeException {
    public CNHIncompativelException(String mensagem) {
        super(mensagem);
    }
}