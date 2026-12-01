package br.edu.ifrs.petbemestar.service;

import java.util.List;

import org.springframework.stereotype.Service;

import br.edu.ifrs.petbemestar.dao.AtendimentoDAO;
import br.edu.ifrs.petbemestar.dominio.Atendimento;

@Service
public class AtendimentoService {
    
	private final AtendimentoDAO AtendimentoDAO;
	
	public AtendimentoService(AtendimentoDAO atendimentoDao) {
		this.AtendimentoDAO = atendimentoDao;
	}
	
	public List<Atendimento> listarTodos() {
		return AtendimentoDAO.listarTodos();
	}
	
	public List<Atendimento> buscarPorCliente(String nome) {
		return AtendimentoDAO.buscarPorCliente(nome);
	}
	
	public void salvar(Atendimento atendimento) {
		AtendimentoDAO.salvar(atendimento);
	}
	
	public void atualizar(Atendimento atendimento) { 
		AtendimentoDAO.atualizar(atendimento);
	}
	
	public void remover(Long id) {
		AtendimentoDAO.remover(id);
	}
	
	public List<Atendimento> listarPorCliente(Long clienteId) {
		return AtendimentoDAO.listarPorCliente(clienteId);
	}
	
	public Atendimento buscarPorId(Long id) {
		return AtendimentoDAO.buscarPorId(id);
	}
	
}
