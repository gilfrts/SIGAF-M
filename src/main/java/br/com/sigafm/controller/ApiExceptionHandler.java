package br.com.sigafm.controller;

import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.http.*;

import java.util.*;

import br.com.sigafm.exception.*;

@RestControllerAdvice
public class ApiExceptionHandler {
    @ExceptionHandler(MethodArgumentNotValidException.class)
    ResponseEntity<?> validation(MethodArgumentNotValidException e) {
        return ResponseEntity.badRequest().body(Map.of("erro", "Dados inválidos.", "detalhes", e.getBindingResult().getFieldErrors().stream().map(f -> f.getField() + ": " + f.getDefaultMessage()).toList()));
    }

    @ExceptionHandler(RecursoNaoEncontradoException.class)
    ResponseEntity<?> notFound(RuntimeException e) {
        return ResponseEntity.status(404).body(Map.of("erro", e.getMessage()));
    }

    @ExceptionHandler({IllegalArgumentException.class, IllegalStateException.class, TransicaoEstadoInvalidaException.class, VeiculoEmManutencaoException.class, CNHIncompativelException.class, CNHVencidaException.class, ConflitoAgendamentoException.class, QuilometragemInvalidaException.class, OrdemServicoIncompletaException.class, EstoqueInsuficienteException.class})
    ResponseEntity<?> badRequest(RuntimeException e) {
        return ResponseEntity.badRequest().body(Map.of("erro", e.getMessage()));
    }
}
