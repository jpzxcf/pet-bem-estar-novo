package br.edu.ifrs.petbemestar.web;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import br.edu.ifrs.petbemestar.dominio.Atendimento;
import br.edu.ifrs.petbemestar.dominio.Cliente;
import br.edu.ifrs.petbemestar.dominio.StatusAtendimento;
import br.edu.ifrs.petbemestar.service.AtendimentoService;
import br.edu.ifrs.petbemestar.service.ClienteService;

@Controller
public class FidelidadeController {

	public FidelidadeController(AtendimentoService atendimentoService, ClienteService clienteService) {
        this.atendimentoService = atendimentoService;
        this.clienteService = clienteService;
    }
	
	private AtendimentoService atendimentoService;
	 private ClienteService clienteService;
		
	 @GetMapping("/fidelidades")
	 public String fidelidades(@RequestParam(name = "nome", required = false) String nome, Model model) {
	     Map<Long, Integer> quantidades = new HashMap<>();
	     List<Cliente> clientesComAtendimento = new ArrayList<>();

	     String filtro = (nome != null) ? nome.trim().toLowerCase() : "";

	     for (Cliente cliente : clienteService.listarTodos()) {
	         if (!filtro.isEmpty()) {
	             String nomeCliente = (cliente.getNome() != null) ? cliente.getNome().toLowerCase() : "";
	             if (!nomeCliente.contains(filtro)) {
	                 continue;
	             }
	         }

	         List<Atendimento> lista = atendimentoService.listarPorCliente(cliente.getId());
	         int total = 0;
	         if (lista != null) {
	             for (Atendimento a : lista) {
	                 if (a.getStatus() == StatusAtendimento.REALIZADO) {
	                     total++;
	                 }
	             }
	         }

	         if (total > 0) {
	             clientesComAtendimento.add(cliente);
	             quantidades.put(cliente.getId(), total);
	         }
	     }

	     model.addAttribute("clientes", clientesComAtendimento);
	     model.addAttribute("quantidades", quantidades);
	     model.addAttribute("nomeBusca", nome);
	     return "fidelidades";
	 }
}
