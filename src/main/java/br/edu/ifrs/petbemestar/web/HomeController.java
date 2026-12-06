package br.edu.ifrs.petbemestar.web;

import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import br.edu.ifrs.petbemestar.dominio.Atendimento;
import br.edu.ifrs.petbemestar.dominio.StatusAtendimento;
import br.edu.ifrs.petbemestar.service.AtendimentoService;

@Controller
public class HomeController {

    private final AtendimentoService atendimentoService;

    public HomeController(AtendimentoService atendimentoService) {
        this.atendimentoService = atendimentoService;
    }

    @GetMapping("/")
    public String inicio(Model model) {
        LocalDate hoje = LocalDate.now();
        List<Atendimento> atendimentosHoje = atendimentoService.listarDoDia(hoje);

        model.addAttribute("hoje", hoje);
        model.addAttribute("atendimentosHoje", atendimentosHoje);
        model.addAttribute("statusOpcoes", StatusAtendimento.values());
        return "inicio";
    }
}
