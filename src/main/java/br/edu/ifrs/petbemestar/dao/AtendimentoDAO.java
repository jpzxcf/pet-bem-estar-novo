package br.edu.ifrs.petbemestar.dao;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import br.edu.ifrs.petbemestar.dominio.Atendimento;

public interface AtendimentoDAO {
	List<Atendimento> listarTodos();
	List<Atendimento> buscarPorCliente(String nome);
	Atendimento buscarPorId(Long id);
	void salvar(Atendimento atendimento);
	void atualizar(Atendimento atendimento);
	void remover(Long id);
	List<Atendimento> listarPorCliente(Long clienteId);
	List<Atendimento> listarPorAnimal(Long animalId);
	boolean existeConflitoHorario(LocalDateTime dataAtendimento, Long ignorarId);
	List<Atendimento> listarRealizadosNoPeriodo(LocalDateTime inicio, LocalDateTime fim);
	BigDecimal calcularFaturamentoNoPeriodo(LocalDateTime inicio, LocalDateTime fim);
	List<Atendimento> listarNoPeriodo(LocalDateTime inicio, LocalDateTime fim);
}
