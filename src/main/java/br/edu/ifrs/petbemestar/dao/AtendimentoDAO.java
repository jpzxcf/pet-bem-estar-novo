package br.edu.ifrs.petbemestar.dao;

import java.util.List;

import br.edu.ifrs.petbemestar.dominio.Atendimento;
import br.edu.ifrs.petbemestar.dominio.Cliente;

public interface AtendimentoDAO {
	List<Atendimento> listarTodos();
	List<Atendimento> buscarPorCliente(String nome);
	Atendimento buscarPorId(Long id);
	void salvar(Atendimento atendimento);
	void atualizar(Atendimento atendimento);
	void remover(Long id);
	List<Atendimento> listarPorCliente(Long clienteId);
	
}
