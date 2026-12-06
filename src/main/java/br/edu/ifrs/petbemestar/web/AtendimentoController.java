package br.edu.ifrs.petbemestar.web;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import br.edu.ifrs.petbemestar.dominio.Animal;
import br.edu.ifrs.petbemestar.dominio.Atendimento;
import br.edu.ifrs.petbemestar.dominio.StatusAtendimento;
import br.edu.ifrs.petbemestar.dominio.TipoServico;
import br.edu.ifrs.petbemestar.service.AnimalService;
import br.edu.ifrs.petbemestar.service.AtendimentoService;
import br.edu.ifrs.petbemestar.service.ClienteService;
import br.edu.ifrs.petbemestar.service.RegraDeNegocioException;
import jakarta.validation.Valid;

@Controller
public class AtendimentoController {

    private final AtendimentoService atendimentoService;
    private final ClienteService clienteService;
    private final AnimalService animalService;

    public AtendimentoController(AtendimentoService atendimentoService, ClienteService clienteService, AnimalService animalService) {
        this.atendimentoService = atendimentoService;
        this.clienteService = clienteService;
        this.animalService = animalService;
    }

    private void carregarOpcoesFormulario(Model model) {
        model.addAttribute("animais", animalService.listarTodos());
        model.addAttribute("tiposServico", TipoServico.values());
        model.addAttribute("statusOpcoes", StatusAtendimento.values());
    }

    @GetMapping("/atendimentos")
    public String listar(@RequestParam(name = "nome", required = false) String nome, Model model) {
        if (nome != null && !nome.isBlank()) {
            model.addAttribute("atendimentos", atendimentoService.buscarPorCliente(nome.trim()));
        } else {
            model.addAttribute("atendimentos", atendimentoService.listarTodos());
        }
        model.addAttribute("nomeBusca", nome);
        model.addAttribute("statusOpcoes", StatusAtendimento.values());
        return "atendimentos";
    }

    @GetMapping("/atendimentos/novo")
    public String novo(Model model) {
        model.addAttribute("atendimento", new Atendimento());
        carregarOpcoesFormulario(model);
        return "form-atendimento";
    }

    @GetMapping("/atendimentos/editar/{id}")
    public String editar(@PathVariable Long id, Model model) {
        Atendimento atendimento = atendimentoService.buscarPorId(id);
        model.addAttribute("atendimento", atendimento);
        carregarOpcoesFormulario(model);
        return "form-atendimento";
    }

    @PostMapping("/atendimentos/salvar")
    public String salvar(@Valid @ModelAttribute("atendimento") Atendimento atendimento, BindingResult result, Model model) {
        if (result.hasErrors()) {
            model.addAttribute("erro", "Preencha todos os campos obrigatórios corretamente.");
            carregarOpcoesFormulario(model);
            return "form-atendimento";
        }

        if (atendimento.getAnimalAtendido() != null && atendimento.getAnimalAtendido().getId() != null) {
            Animal animal = animalService.buscarPorId(atendimento.getAnimalAtendido().getId());
            if (animal != null) {
                atendimento.setAnimalAtendido(animal);
                atendimento.setNomeCliente(animal.getDono());
            }
        }

        try {
            if (atendimento.getId() == null) {
                atendimentoService.salvar(atendimento);
            } else {
                atendimentoService.atualizar(atendimento);
            }
            return "redirect:/atendimentos";
        } catch (RegraDeNegocioException e) {
            model.addAttribute("erro", e.getMessage());
            carregarOpcoesFormulario(model);
            return "form-atendimento";
        }
    }

    @PostMapping("/atendimentos/{id}/status")
    public String alterarStatus(@PathVariable Long id,
                                @RequestParam StatusAtendimento status,
                                @RequestParam(required = false) String origem,
                                RedirectAttributes redirectAttributes) {
        try {
            atendimentoService.alterarStatus(id, status);
        } catch (RegraDeNegocioException e) {
            redirectAttributes.addFlashAttribute("erro", e.getMessage());
        }
        if ("home".equals(origem)) {
            return "redirect:/";
        }
        return "redirect:/atendimentos";
    }

    @PostMapping("/atendimentos/remover/{id}")
    public String remover(@PathVariable Long id) {
        atendimentoService.remover(id);
        return "redirect:/atendimentos";
    }

    @PostMapping("/atendimentos/remover")
    public String removerPorParametro(@RequestParam Long id) {
        atendimentoService.remover(id);
        return "redirect:/atendimentos";
    }
}
