package br.edu.ifrs.petbemestar.web;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import br.edu.ifrs.petbemestar.dominio.Atendimento;
import br.edu.ifrs.petbemestar.dominio.Cliente;
import br.edu.ifrs.petbemestar.service.AnimalService;
import br.edu.ifrs.petbemestar.service.AtendimentoService;
import br.edu.ifrs.petbemestar.service.ClienteService;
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
    
    private void carregarOpcoesFormulario(Model model, Long clienteId) {
        model.addAttribute("clientes", clienteService.listarTodos());
        model.addAttribute("animais", clienteId != null
                ? clienteService.listarAnimais(clienteId)
                : animalService.listarTodos());
    }
    
    @GetMapping("/atendimentos")
    public String listar(@RequestParam(name = "nome", required = false) String nome, Model model) {
        if (nome != null && !nome.isBlank()) {
            model.addAttribute("atendimentos", atendimentoService.buscarPorCliente(nome.trim()));
        } else {
            model.addAttribute("atendimentos", atendimentoService.listarTodos());
        }
        model.addAttribute("nomeBusca", nome);
        return "atendimentos";
    }

    @GetMapping("/atendimentos/novo")
    public String novo(@RequestParam(required = false) Long clienteId, Model model) {
        Atendimento atendimento = new Atendimento();
        if (clienteId != null) {
            Cliente c = new Cliente();
            c.setId(clienteId);
            atendimento.setNomeCliente(c);
        }
        model.addAttribute("atendimento", atendimento);
        carregarOpcoesFormulario(model, clienteId);
        return "form-atendimento";
    }

    @GetMapping("/atendimentos/editar/{id}")
    public String editar(@PathVariable Long id,@RequestParam(required = false) Long clienteId,Model model) {
        Atendimento atendimento = atendimentoService.buscarPorId(id);
        Long idCliente = (clienteId != null) ? clienteId : atendimento.getNomeCliente().getId();
        model.addAttribute("atendimento", atendimento);
        carregarOpcoesFormulario(model, idCliente);
        return "form-atendimento";
    }

    @PostMapping("/atendimentos/salvar")
    public String salvar(@Valid @ModelAttribute("atendimento") Atendimento atendimento,BindingResult result,Model model) {
        if (result.hasErrors()) {
        	model.addAttribute("erro", "Preencha cliente, animal e uma data válida.");
            model.addAttribute("clientes", clienteService.listarTodos());
            model.addAttribute("animais", animalService.listarTodos());
            return "form-atendimento";
        }

        if (atendimento.getId() == null) {
            atendimentoService.salvar(atendimento);
        } else {
            atendimentoService.atualizar(atendimento);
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
