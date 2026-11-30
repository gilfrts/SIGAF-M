package br.com.sigafm.controller.api;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import br.com.sigafm.model.Motorista;
import br.com.sigafm.service.MotoristaService;

import java.util.*;

@RestController
@RequestMapping("/api/motoristas")
public class MotoristaController {
    private final MotoristaService service;

    public MotoristaController(MotoristaService s) {
        service = s;
    }

    @GetMapping
    public List<Motorista> listar() {
        return service.listar();
    }

    @GetMapping("/{id}")
    public Motorista buscar(@PathVariable Long id) {
        return service.buscar(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Motorista criar(@RequestBody Motorista e) {
        return service.salvar(e);
    }

    @PutMapping("/{id}")
    public Motorista atualizar(@PathVariable Long id, @RequestBody Motorista e) {
        return service.salvar(e);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMIN')")
    public void excluir(@PathVariable Long id) {
        service.excluir(id);
    }
}