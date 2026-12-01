package br.com.sigafm.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.ui.Model;
import org.springframework.security.core.Authentication;
import br.com.sigafm.service.*;

@Controller
public class PaginaController {
    private final VeiculoService veiculos;
    private final MotoristaService motoristas;
    private final SecretariaService secretarias;
    private final SolicitacaoViagemService solicitacoes;
    private final AbastecimentoService abastecimentos;
    private final OrdemServicoService ordens;
    private final PecaService pecas;
    private final UsuarioService usuarios;

    public PaginaController(VeiculoService v, MotoristaService m, SecretariaService s, SolicitacaoViagemService sv, AbastecimentoService a, OrdemServicoService o, PecaService p, UsuarioService u) {
        veiculos = v;
        motoristas = m;
        secretarias = s;
        solicitacoes = sv;
        abastecimentos = a;
        ordens = o;
        pecas = p;
        usuarios = u;
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/")
    public String dashboard(Model model, Authentication authentication) {
        model.addAttribute("totalVeiculos", veiculos.listar().size());
        model.addAttribute("totalMotoristas", motoristas.listar().size());
        model.addAttribute("totalSolicitacoes", solicitacoes.listar().size());
        model.addAttribute("totalOrdens", ordens.listar().size());
        model.addAttribute("usuario", authentication.getName());
        model.addAttribute("admin", authentication.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_ADMIN")));
        return "dashboard";
    }
}
