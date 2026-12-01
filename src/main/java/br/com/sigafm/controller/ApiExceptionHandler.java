package br.com.sigafm.controller;

import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.http.*;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.dao.PessimisticLockingFailureException;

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

    @ExceptionHandler({DataIntegrityViolationException.class, OptimisticLockingFailureException.class,
            PessimisticLockingFailureException.class, ConflitoAgendamentoException.class,
            TransicaoEstadoInvalidaException.class, VeiculoEmManutencaoException.class,
            EstoqueInsuficienteException.class, IllegalStateException.class})
    ResponseEntity<?> conflict(Exception e) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of(
                "erro", "A operação conflita com dados relacionados ou com uma alteração concorrente."
        ));
    }

    @ExceptionHandler({IllegalArgumentException.class, CNHIncompativelException.class,
            CNHVencidaException.class, QuilometragemInvalidaException.class,
            OrdemServicoIncompletaException.class})
    ResponseEntity<?> badRequest(RuntimeException e) {
        return ResponseEntity.badRequest().body(Map.of("erro", e.getMessage()));
    }
}
