package br.com.sigafm.controller.api;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import br.com.sigafm.model.Secretaria;
import br.com.sigafm.service.SecretariaService;

import java.util.*;

@RestController
@RequestMapping("/api/secretarias")
public class SecretariaController {
    private final SecretariaService service;

    public SecretariaController(SecretariaService s) {
        service = s;
    }

    @GetMapping
    public List<Secretaria> listar() {
        return service.listar();
    }

    @GetMapping("/{id}")
    public Secretaria buscar(@PathVariable Long id) {
        return service.buscar(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Secretaria criar(@RequestBody Secretaria e) {
        return service.salvar(e);
    }

    @PutMapping("/{id}")
    public Secretaria atualizar(@PathVariable Long id, @RequestBody Secretaria e) {
        return service.salvar(e);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMIN')")
    public void excluir(@PathVariable Long id) {
        service.excluir(id);
    }
}